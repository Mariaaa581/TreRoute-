package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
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
 * Prova la pagina JSP con il dettaglio di un passaggio, con un server vero e da visitatore.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DettaglioJspTest {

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

    /** Pubblica un passaggio del martedì, con il punto d'incontro e gli altri testi se richiesti. */
    private Ride pubblica(LocalTime orario, boolean conTesti) {
        DriverRole guida = new DriverRole();
        Vehicle auto = new Vehicle("Fiat Panda", "DE001AA", 5);
        // i passaggi si salvano nel database, quindi il conducente e il veicolo vanno registrati
        userService.register(new User("Marco", "Rossi", "dettaglio.%s@example.com".formatted(UUID.randomUUID()),
                "segreta"), guida);
        userService.addVehicle(guida, auto);
        Zone partenza = new Zone("Zogno");
        Zone arrivo = new Zone("Clusone");
        RideBuilder passaggio = new RideBuilder()
                .driver(guida)
                .vehicle(auto)
                .route(partenza, arrivo)
                .schedule(orario, Set.of(DayOfWeek.TUESDAY))
                .offeredSeats(3)
                .price(rideService.maxPrice(partenza, arrivo, 3));
        if (conTesti) {
            passaggio.meetingPoint("Davanti alla stazione")
                    .notes("Si parte puntuali")
                    .tolls("Nessun pedaggio")
                    .luggage("Solo uno zaino");
        }
        return rideService.publishRide(passaggio.build());
    }

    @Test
    void ilVisitatoreVedeTuttiIDatiDelPassaggio() throws Exception {
        Ride ride = pubblica(LocalTime.of(6, 45), true);

        HttpResponse<String> pagina = apri("/passaggi/dettaglio/" + ride.getId());

        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Zogno - Clusone"));
        assertTrue(pagina.body().contains("06:45"));
        assertTrue(pagina.body().contains("marted\u00ec"));
        assertTrue(pagina.body().contains("Posti liberi: 3"));
        assertTrue(pagina.body().contains("Punto d'incontro: Davanti alla stazione"));
        assertTrue(pagina.body().contains("Note: Si parte puntuali"));
        assertTrue(pagina.body().contains("Pedaggi: Nessun pedaggio"));
        assertTrue(pagina.body().contains("Bagagli: Solo uno zaino"));
    }

    @Test
    void iTestiNonScrittiNonCompaiono() throws Exception {
        Ride ride = pubblica(LocalTime.of(12, 0), false);

        String pagina = apri("/passaggi/dettaglio/" + ride.getId()).body();

        assertTrue(pagina.contains("Zogno - Clusone"));
        assertFalse(pagina.contains("Punto d'incontro"));
        assertFalse(pagina.contains("Bagagli"));
    }

    @Test
    void unPassaggioCheNonCeDa404() throws Exception {
        assertEquals(404, apri("/passaggi/dettaglio/999999").statusCode());
    }

    @Test
    void unPassaggioAnnullatoDa404() throws Exception {
        Ride ride = pubblica(LocalTime.of(13, 0), false);
        rideService.cancelRide(ride);

        assertEquals(404, apri("/passaggi/dettaglio/" + ride.getId()).statusCode());
    }

    @Test
    void iRisultatiDellaRicercaPortanoAlDettaglio() throws Exception {
        Ride ride = pubblica(LocalTime.of(20, 0), false);

        String pagina = apri("/passaggi/cerca?from=Zogno&to=Clusone&day=TUESDAY&time=20:00").body();

        assertTrue(pagina.contains("href=\"/passaggi/dettaglio/" + ride.getId() + "\""));
    }

    @Test
    void ilDettaglioSiLeggeAncheInInglese() throws Exception {
        Ride ride = pubblica(LocalTime.of(14, 0), true);

        String pagina = apri("/passaggi/dettaglio/" + ride.getId() + "?lang=en").body();

        assertTrue(pagina.contains("Meeting point: Davanti alla stazione"));
        assertTrue(pagina.contains("Tuesday"));
    }
}