package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Base64;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Prova l'API REST per chiedere un posto (FUN.10, NFR.4) con un server vero, come farebbe Postman: email e
 * password con HTTP Basic e i dati in JSON.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookingApiTest {

    private static final String CONDUCENTE = "api.prenota.guida@example.com";
    private static final String PASSEGGERO = "api.prenota.passeggero@example.com";
    private static final String PASSWORD = "segreta";

    @LocalServerPort
    private int porta;

    @Autowired
    private RideService rideService;

    @Autowired
    private UserService userService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private DriverRole guida;

    @BeforeEach
    void registraConducenteEPasseggero() {
        if (userService.findByEmail(CONDUCENTE) == null) {
            DriverRole conducente = new DriverRole();
            userService.register(new User("Luca", "Verdi", CONDUCENTE, passwordEncoder.encode(PASSWORD)),
                    conducente);
            userService.addVehicle(conducente, new Vehicle("Fiat Panda", "AP002AA", 5));
            userService.register(new User("Sara", "Neri", PASSEGGERO, passwordEncoder.encode(PASSWORD)),
                    new PassengerRole());
        }
        guida = (DriverRole) userService.findByEmail(CONDUCENTE).getRole();
    }

    /** Pubblica un passaggio del lunedì e del venerdì con i posti indicati. */
    private Ride pubblica(int posti) {
        Zone partenza = new Zone("Ponte San Pietro");
        Zone arrivo = new Zone("Treviglio");
        return rideService.publishRide(new RideBuilder()
                .driver(guida)
                .vehicle(guida.getVehicles().get(0))
                .route(partenza, arrivo)
                .schedule(LocalTime.of(8, 0), Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
                .offeredSeats(posti)
                .price(rideService.maxPrice(partenza, arrivo, posti))
                .build());
    }

    /** Invia una richiesta all'API, con email e password se l'email c'è. */
    private HttpResponse<String> chiedi(String email, String corpo) throws Exception {
        HttpRequest.Builder richiesta = HttpRequest
                .newBuilder(URI.create("http://localhost:" + porta + "/api/prenotazioni"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corpo));
        if (email != null) {
            byte[] credenziali = (email + ":" + PASSWORD).getBytes(StandardCharsets.UTF_8);
            richiesta.header("Authorization", "Basic " + Base64.getEncoder().encodeToString(credenziali));
        }
        return HttpClient.newHttpClient().send(richiesta.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String richiesta(Long passaggio, String giorno) {
        return "{\"ride\": %d, \"days\": [\"%s\"]}".formatted(passaggio, giorno);
    }

    @Test
    void ilPasseggeroChiedeUnPosto() throws Exception {
        Ride ride = pubblica(3);

        HttpResponse<String> risposta = chiedi(PASSEGGERO, richiesta(ride.getId(), "MONDAY"));

        assertEquals(201, risposta.statusCode());
        JsonNode dati = new ObjectMapper().readTree(risposta.body());
        assertEquals("REQUESTED", dati.get("status").asText());
        assertEquals(ride.getId().longValue(), dati.get("ride").asLong());
        assertEquals("MONDAY", dati.get("days").get(0).asText());
        assertEquals(1, bookingService.getBookingsForRide(ride).size());
    }

    @Test
    void unaSecondaRichiestaPerLoStessoPassaggioVieneRifiutata() throws Exception {
        Ride ride = pubblica(3);
        assertEquals(201, chiedi(PASSEGGERO, richiesta(ride.getId(), "MONDAY")).statusCode());

        HttpResponse<String> risposta = chiedi(PASSEGGERO, richiesta(ride.getId(), "FRIDAY"));

        assertEquals(409, risposta.statusCode());
        assertTrue(risposta.body().contains("Hai gi"));
        assertEquals(1, bookingService.getBookingsForRide(ride).size());
    }

    @Test
    void seIPostiSonoFinitiNonSiPrenota() throws Exception {
        Ride ride = pubblica(1);
        Booking altra = bookingService.requestSeat(ride, new PassengerRole(), Set.of(DayOfWeek.MONDAY));
        bookingService.accept(altra);

        HttpResponse<String> risposta = chiedi(PASSEGGERO, richiesta(ride.getId(), "MONDAY"));

        assertEquals(409, risposta.statusCode());
        assertTrue(risposta.body().contains("I posti sono finiti"));
    }

    @Test
    void senzaUnGiornoDelPassaggioNonSiPrenota() throws Exception {
        Ride ride = pubblica(3);

        assertEquals(400, chiedi(PASSEGGERO, richiesta(ride.getId(), "SUNDAY")).statusCode());
        assertEquals(400, chiedi(PASSEGGERO, "{\"ride\": %d}".formatted(ride.getId())).statusCode());
        assertTrue(bookingService.getBookingsForRide(ride).isEmpty());
    }

    @Test
    void unPassaggioCheNonCeOAnnullatoDa404() throws Exception {
        Ride annullato = pubblica(3);
        rideService.cancelRide(annullato);

        assertEquals(404, chiedi(PASSEGGERO, richiesta(annullato.getId(), "MONDAY")).statusCode());
        assertEquals(404, chiedi(PASSEGGERO, richiesta(999999L, "MONDAY")).statusCode());
        assertEquals(404, chiedi(PASSEGGERO, "{}").statusCode());
    }

    @Test
    void soloUnPasseggeroCheHaFattoLAccessoPuoPrenotare() throws Exception {
        Ride ride = pubblica(3);

        assertEquals(401, chiedi(null, richiesta(ride.getId(), "MONDAY")).statusCode());
        assertEquals(403, chiedi(CONDUCENTE, richiesta(ride.getId(), "MONDAY")).statusCode());
        assertTrue(bookingService.getBookingsForRide(ride).isEmpty());
    }
}