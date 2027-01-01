package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Prova la pagina JSP «Cerca un passaggio» con un server vero, da visitatore, cioè senza fare l'accesso.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RicercaJspTest {

    @LocalServerPort
    private int porta;

    @Autowired
    private RideService rideService;

    @Autowired
    private UserService userService;

    private HttpResponse<String> apri(String indirizzo) throws Exception {
        HttpRequest richiesta = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + indirizzo))
                .GET()
                .build();
        return HttpClient.newHttpClient().send(richiesta, HttpResponse.BodyHandlers.ofString());
    }

    /** Pubblica un passaggio del lunedì al prezzo massimo e restituisce il prezzo con due decimali. */
    private String pubblica(String da, String a, LocalTime orario) {
        DriverRole guida = new DriverRole();
        Vehicle auto = new Vehicle("Fiat Panda", "CE001AA", 5);
        // i passaggi si salvano nel database, quindi il conducente e il veicolo vanno registrati
        userService.register(new User("Marco", "Rossi", "ricerca.%s@example.com".formatted(UUID.randomUUID()),
                "segreta"), guida);
        userService.addVehicle(guida, auto);
        Zone partenza = new Zone(da);
        Zone arrivo = new Zone(a);
        return rideService.publishRide(new RideBuilder()
                .driver(guida)
                .vehicle(auto)
                .route(partenza, arrivo)
                .schedule(orario, Set.of(DayOfWeek.MONDAY))
                .offeredSeats(3)
                .price(rideService.maxPrice(partenza, arrivo, 3))
                .build())
                .getPrice().setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }

    @Test
    void ilVisitatoreApreLaRicercaSenzaAccesso() throws Exception {
        HttpResponse<String> pagina = apri("/passaggi/cerca");

        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Cerca un passaggio"));
        assertTrue(pagina.body().contains("Sarnico"));
        assertFalse(pagina.body().contains("Nessun passaggio trovato."));
    }

    @Test
    void mostraAlMassimoDuePassaggiConTuttiIDati() throws Exception {
        String prezzo = pubblica("Clusone", "Sarnico", LocalTime.of(7, 0));
        pubblica("Clusone", "Sarnico", LocalTime.of(7, 15));
        pubblica("Clusone", "Sarnico", LocalTime.of(7, 40));

        String pagina = apri("/passaggi/cerca?from=Clusone&to=Sarnico&day=MONDAY&time=06:50").body();

        assertTrue(pagina.contains("Clusone - Sarnico - 07:00"));
        assertTrue(pagina.contains("Clusone - Sarnico - 07:40"));
        assertFalse(pagina.contains("Clusone - Sarnico - 07:15"));
        assertTrue(pagina.contains("luned\u00ec"));
        assertTrue(pagina.contains("Posti liberi: 3"));
        assertTrue(pagina.contains("Prezzo per persona a viaggio: " + prezzo.replace('.', ',')));
    }

    @Test
    void seNonCiSonoPassaggiLoDice() throws Exception {
        String pagina = apri("/passaggi/cerca?from=Zogno&to=Sarnico&day=SUNDAY&time=10:00").body();

        assertTrue(pagina.contains("Nessun passaggio trovato."));
    }

    @Test
    void seMancanoDeiCampiLoDice() throws Exception {
        HttpResponse<String> pagina = apri("/passaggi/cerca?from=Clusone&to=&day=MONDAY&time=");

        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Scegli le due zone"));
        assertFalse(pagina.body().contains("Nessun passaggio trovato."));
    }

    @Test
    void laRicercaSiLeggeAncheInInglese() throws Exception {
        String prezzo = pubblica("Sarnico", "Clusone", LocalTime.of(9, 0));

        String pagina = apri("/passaggi/cerca?from=Sarnico&to=Clusone&day=MONDAY&time=08:00&lang=en").body();

        assertTrue(pagina.contains("Find a ride"));
        assertTrue(pagina.contains("Monday"));
        assertTrue(pagina.contains("Price per person per trip: " + prezzo));
    }

    @Test
    void laPrimaPaginaPortaAllaRicerca() throws Exception {
        String pagina = apri("/").body();

        assertTrue(pagina.contains("href=\"/passaggi/cerca\""));
        assertTrue(pagina.contains("Cerca un passaggio"));
    }
}