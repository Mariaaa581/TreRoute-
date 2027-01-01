package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Prova l'API REST per pubblicare un passaggio (FUN.5, FUN.7, NFR.3, NFR.4) con un server vero, come farebbe
 * Postman: email e password con HTTP Basic e i dati in JSON.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RideApiTest {

    private static final String CONDUCENTE = "api.conducente@example.com";
    private static final String PASSWORD = "segreta";
    private static final String JSON = "application/json";

    @LocalServerPort
    private int porta;

    @Autowired
    private RideService rideService;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void registraIlConducente() {
        if (userService.findByEmail(CONDUCENTE) == null) {
            DriverRole guida = new DriverRole();
            userService.register(new User("Luca", "Verdi", CONDUCENTE, passwordEncoder.encode(PASSWORD)), guida);
            userService.addVehicle(guida, new Vehicle("Fiat Panda", "AP001AA", 5));
        }
    }

    /** Invia una richiesta all'API, con email e password se l'email c'è. */
    private HttpResponse<String> invia(String email, String password, String tipo, String corpo) throws Exception {
        HttpRequest.Builder richiesta = HttpRequest
                .newBuilder(URI.create("http://localhost:" + porta + "/api/passaggi"))
                .header("Content-Type", tipo)
                .POST(HttpRequest.BodyPublishers.ofString(corpo));
        if (email != null) {
            byte[] credenziali = (email + ":" + password).getBytes(StandardCharsets.UTF_8);
            richiesta.header("Authorization", "Basic " + Base64.getEncoder().encodeToString(credenziali));
        }
        return HttpClient.newHttpClient().send(richiesta.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** I dati di un passaggio da Ponte San Pietro, con la zona di arrivo e il prezzo indicati. */
    private static String passaggio(String arrivo, BigDecimal prezzo) {
        return """
                {"vehicle": "AP001AA", "from": "Ponte San Pietro", "to": "%s", "time": "07:45",
                 "days": ["MONDAY", "FRIDAY"], "seats": 3, "price": %s, "meetingPoint": "Davanti alla stazione"}
                """.formatted(arrivo, prezzo.toPlainString());
    }

    @Test
    void unPassaggioValidoVienePubblicato() throws Exception {
        BigDecimal prezzo = rideService.maxPrice(new Zone("Ponte San Pietro"), new Zone("Albino"), 3);

        HttpResponse<String> risposta = invia(CONDUCENTE, PASSWORD, JSON, passaggio("Albino", prezzo));

        assertEquals(201, risposta.statusCode());
        JsonNode dati = new ObjectMapper().readTree(risposta.body());
        long id = dati.get("id").asLong();
        assertTrue(risposta.headers().firstValue("Location").orElse("").endsWith("/passaggi/dettaglio/" + id));
        assertEquals("07:45", dati.get("time").asText());
        assertEquals("FRIDAY", dati.get("days").get(1).asText());
        Ride ride = rideService.findById(id).orElseThrow();
        assertEquals("Davanti alla stazione", ride.getMeetingPoint());
        assertEquals(CONDUCENTE, userService.findByRole(ride.getDriver()).getEmail());
    }

    @Test
    void unPrezzoSopraIlMassimoNonVieneSalvato() throws Exception {
        Zone partenza = new Zone("Ponte San Pietro");
        Zone arrivo = new Zone("Sarnico");
        BigDecimal troppo = rideService.maxPrice(partenza, arrivo, 3).add(new BigDecimal("0.01"));

        HttpResponse<String> risposta = invia(CONDUCENTE, PASSWORD, JSON, passaggio("Sarnico", troppo));

        assertEquals(400, risposta.statusCode());
        assertTrue(risposta.body().contains("supera il massimo consentito"));
        assertTrue(rideService.search(partenza, arrivo, DayOfWeek.MONDAY, LocalTime.MIN).isEmpty());
    }

    @Test
    void senzaDatiLaRispostaElencaGliErrori() throws Exception {
        HttpResponse<String> risposta = invia(CONDUCENTE, PASSWORD, JSON, "{}");

        assertEquals(400, risposta.statusCode());
        // veicolo, zone, orario, giorni e prezzo
        assertEquals(5, new ObjectMapper().readTree(risposta.body()).get("errors").size());
    }

    @Test
    void senzaAccessoOConLaPasswordSbagliataNonSiPubblica() throws Exception {
        assertEquals(401, invia(null, null, JSON, "{}").statusCode());
        assertEquals(401, invia(CONDUCENTE, "sbagliata", JSON, "{}").statusCode());
    }

    @Test
    void unPasseggeroNonPuoPubblicare() throws Exception {
        assertEquals(403, invia(DemoDataLoader.PASSENGER_EMAIL, DemoDataLoader.DEMO_PASSWORD, JSON, "{}")
                .statusCode());
    }

    @Test
    void siAccettaSoloIlJson() throws Exception {
        assertEquals(415, invia(CONDUCENTE, PASSWORD, "application/x-www-form-urlencoded", "from=Dalmine")
                .statusCode());
    }
}