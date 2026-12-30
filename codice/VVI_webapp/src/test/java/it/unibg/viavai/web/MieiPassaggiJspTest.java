package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.BookingStatus;
import it.unibg.viavai.booking.NotificationService;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Prova la pagina JSP «I miei passaggi» del conducente con un server vero e con un browser finto che si ricorda
 * i cookie, come RichiesteJspTest.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MieiPassaggiJspTest {

    private static final Pattern TOKEN_CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    private static final String PASSWORD = "segreta123";

    @LocalServerPort
    private int porta;

    @Autowired
    private UserService userService;

    @Autowired
    private RideService rideService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private HttpClient browser;

    @BeforeEach
    void apriUnBrowserCheRicordaICookie() {
        browser = HttpClient.newBuilder()
                .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    private HttpResponse<String> apri(String indirizzo) throws Exception {
        HttpRequest richiesta = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + indirizzo))
                .GET()
                .build();
        return browser.send(richiesta, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> invia(String indirizzo, Map<String, String> campi) throws Exception {
        String corpo = campi.entrySet().stream()
                .map(campo -> URLEncoder.encode(campo.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(campo.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest richiesta = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + indirizzo))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(corpo))
                .build();
        return browser.send(richiesta, HttpResponse.BodyHandlers.ofString());
    }

    private String tokenCsrfDi(HttpResponse<String> pagina) {
        Matcher trovato = TOKEN_CSRF.matcher(pagina.body());
        assertTrue(trovato.find(), "la pagina non ha il token CSRF");
        return trovato.group(1);
    }

    private void accedi(String email) throws Exception {
        apriUnBrowserCheRicordaICookie();
        String token = tokenCsrfDi(apri("/login"));
        assertEquals(302,
                invia("/login", Map.of("email", email, "password", PASSWORD, "_csrf", token)).statusCode());
    }

    private User registra(String email, Role ruolo) {
        return userService.register(new User("Anna", "Bianchi", email, passwordEncoder.encode(PASSWORD)), ruolo);
    }

    /** Registra un conducente nuovo e pubblica un suo passaggio del lunedì. */
    private Ride pubblica(String email, String targa, LocalTime orario) {
        DriverRole guida = (DriverRole) registra(email, new DriverRole()).getRole();
        Vehicle auto = new Vehicle("Fiat Panda", targa, 5);
        userService.addVehicle(guida, auto);
        Zone partenza = new Zone("Seriate");
        Zone arrivo = new Zone("Dalmine");
        return rideService.publishRide(new RideBuilder()
                .driver(guida)
                .vehicle(auto)
                .route(partenza, arrivo)
                .schedule(orario, Set.of(DayOfWeek.MONDAY))
                .offeredSeats(2)
                .price(rideService.maxPrice(partenza, arrivo, 2))
                .build());
    }

    private HttpResponse<String> annulla(Ride passaggio) throws Exception {
        String token = tokenCsrfDi(apri("/passaggi/miei"));
        return invia("/passaggi/miei/annulla", Map.of("id", String.valueOf(passaggio.getId()), "_csrf", token));
    }

    @Test
    void ilConducenteVedeSoloISuoiPassaggi() throws Exception {
        pubblica("miei.anna@example.com", "MP001AA", LocalTime.of(6, 10));
        pubblica("miei.altro@example.com", "MP002AA", LocalTime.of(6, 20));
        accedi("miei.anna@example.com");

        HttpResponse<String> pagina = apri("/passaggi/miei");

        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Seriate - Dalmine - 06:10"));
        assertTrue(pagina.body().contains("luned\u00ec"));
        assertTrue(pagina.body().contains("Posti liberi: 2"));
        assertFalse(pagina.body().contains("Seriate - Dalmine - 06:20"));
    }

    @Test
    void annullareIlPassaggioAnnullaLePrenotazioniEAvvisaIlPasseggero() throws Exception {
        Ride passaggio = pubblica("miei.annulla@example.com", "MP003AA", LocalTime.of(6, 30));
        User passeggero = registra("miei.passeggero1@example.com", new PassengerRole());
        Booking richiesta = bookingService.requestSeat(passaggio, (PassengerRole) passeggero.getRole(),
                Set.of(DayOfWeek.MONDAY));
        accedi("miei.annulla@example.com");

        HttpResponse<String> risposta = annulla(passaggio);

        assertEquals(302, risposta.statusCode());
        assertTrue(risposta.headers().firstValue("Location").orElseThrow().endsWith("/passaggi/miei?cancelled"));
        assertEquals(RideStatus.CANCELLED, passaggio.getStatus());
        assertEquals(BookingStatus.CANCELLED, richiesta.getStatus());
        assertEquals(2, notificationService.getNotifications(passeggero).size());
        String dopo = apri("/passaggi/miei?cancelled").body();
        assertTrue(dopo.contains("Passaggio annullato."));
        assertTrue(dopo.contains("Non hai passaggi attivi."));
    }

    @Test
    void unAltroConducenteNonPuoAnnullare() throws Exception {
        Ride passaggio = pubblica("miei.titolare@example.com", "MP004AA", LocalTime.of(6, 40));
        pubblica("miei.estraneo@example.com", "MP005AA", LocalTime.of(6, 50));
        accedi("miei.estraneo@example.com");

        HttpResponse<String> risposta = annulla(passaggio);

        assertEquals(404, risposta.statusCode());
        assertEquals(RideStatus.ACTIVE, passaggio.getStatus());
    }

    @Test
    void ilPasseggeroNonEntraNellaPagina() throws Exception {
        registra("miei.passeggero2@example.com", new PassengerRole());
        accedi("miei.passeggero2@example.com");

        assertEquals(403, apri("/passaggi/miei").statusCode());
    }

    @Test
    void ilVisitatoreVaAllAccesso() throws Exception {
        HttpResponse<String> risposta = apri("/passaggi/miei");

        assertEquals(302, risposta.statusCode());
        assertTrue(risposta.headers().firstValue("Location").orElseThrow().endsWith("/login"));
    }

    @Test
    void ilMenuDelConducentePortaAiSuoiPassaggi() throws Exception {
        registra("miei.menu@example.com", new DriverRole());
        accedi("miei.menu@example.com");

        assertTrue(apri("/").body().contains("href=\"/passaggi/miei\""));
    }

    @Test
    void laPaginaSiLeggeAncheInInglese() throws Exception {
        registra("miei.english@example.com", new DriverRole());
        accedi("miei.english@example.com");

        HttpResponse<String> pagina = apri("/passaggi/miei?lang=en");

        assertTrue(pagina.body().contains("My rides"));
        assertTrue(pagina.body().contains("You have no active rides."));
    }
}