package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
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
 * Prova la pagina JSP «Le mie notifiche» con un server vero e con un browser finto che si ricorda i cookie,
 * come VeicoliJspTest.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NotificheJspTest {

    private static final Pattern TOKEN_CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    private static final String PASSWORD = "segreta123";

    @LocalServerPort
    private int porta;

    @Autowired
    private UserService userService;

    @Autowired
    private BookingService bookingService;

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

    private void accedi(String email) throws Exception {
        apriUnBrowserCheRicordaICookie();
        Matcher token = TOKEN_CSRF.matcher(apri("/login").body());
        assertTrue(token.find(), "la pagina non ha il token CSRF");
        String corpo = Map.of("email", email, "password", PASSWORD, "_csrf", token.group(1)).entrySet().stream()
                .map(campo -> URLEncoder.encode(campo.getKey(), StandardCharsets.UTF_8) + "="
                        + URLEncoder.encode(campo.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest richiesta = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + "/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(corpo))
                .build();
        assertEquals(302, browser.send(richiesta, HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    private User registra(String email, Role ruolo) {
        return userService.register(new User("Anna", "Bianchi", email, passwordEncoder.encode(PASSWORD)), ruolo);
    }

    private Booking chiediUnPosto(String emailConducente, String targa, String emailPasseggero) {
        User conducente = registra(emailConducente, new DriverRole());
        User passeggero = registra(emailPasseggero, new PassengerRole());
        DriverRole guida = (DriverRole) conducente.getRole();
        Vehicle auto = new Vehicle("Fiat Panda", targa, 5);
        userService.addVehicle(guida, auto);
        Ride passaggio = new RideBuilder()
                .driver(guida)
                .vehicle(auto)
                .route(new Zone("Seriate"), new Zone("Dalmine"))
                .schedule(LocalTime.of(8, 0), Set.of(DayOfWeek.MONDAY))
                .offeredSeats(2)
                .price(new BigDecimal("1.00"))
                .build();
        return bookingService.requestSeat(passaggio, (PassengerRole) passeggero.getRole(), Set.of(DayOfWeek.MONDAY));
    }

    @Test
    void chiNonHaNotificheVedeUnMessaggio() throws Exception {
        registra("nessuna.notifica@example.com", new PassengerRole());
        accedi("nessuna.notifica@example.com");

        HttpResponse<String> pagina = apri("/notifiche");

        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Non hai notifiche."));
    }

    @Test
    void leNotificheSiVedonoDallaPiuRecente() throws Exception {
        Booking richiesta = chiediUnPosto("guida.ordine@example.com", "NT001AA", "posto.ordine@example.com");
        Thread.sleep(20);
        bookingService.accept(richiesta);
        accedi("posto.ordine@example.com");

        String pagina = apri("/notifiche").body();

        int accettata = pagina.indexOf("Il conducente ha accettato");
        int chiesta = pagina.indexOf("Hai chiesto un posto");
        assertTrue(accettata >= 0 && chiesta > accettata, "prima la notifica più recente, poi le altre");
    }

    @Test
    void ognunoVedeSoloLeSueNotifiche() throws Exception {
        chiediUnPosto("guida.privata@example.com", "NT002AA", "posto.privato@example.com");
        registra("estraneo.notifiche@example.com", new PassengerRole());

        accedi("guida.privata@example.com");
        String delConducente = apri("/notifiche").body();
        assertTrue(delConducente.contains("Hai ricevuto una richiesta"));
        assertTrue(!delConducente.contains("Hai chiesto un posto"));

        accedi("estraneo.notifiche@example.com");
        assertTrue(apri("/notifiche").body().contains("Non hai notifiche."));
    }

    @Test
    void laPaginaEAncheInInglese() throws Exception {
        registra("english.notifiche@example.com", new PassengerRole());
        accedi("english.notifiche@example.com");

        String pagina = apri("/notifiche?lang=en").body();

        assertTrue(pagina.contains("My notifications"));
        assertTrue(pagina.contains("You have no notifications."));
    }

    @Test
    void ancheIlTestoDelleNotificheEInInglese() throws Exception {
        chiediUnPosto("guida.inglese@example.com", "NT003AA", "posto.inglese@example.com");
        accedi("posto.inglese@example.com");

        String pagina = apri("/notifiche?lang=en").body();

        assertTrue(pagina.contains("You asked for a seat on the ride Seriate-Dalmine at 08:00 (Monday)."));
        assertTrue(!pagina.contains("Hai chiesto un posto"));
    }

    @Test
    void dallaPaginaInizialeSiArrivaAlleNotifiche() throws Exception {
        registra("collegamento.notifiche@example.com", new PassengerRole());
        accedi("collegamento.notifiche@example.com");

        assertTrue(apri("/").body().contains("href=\"/notifiche\""));
    }

    @Test
    void senzaAccessoSiVaAllaPaginaDiAccesso() throws Exception {
        HttpResponse<String> risposta = apri("/notifiche");

        assertEquals(302, risposta.statusCode());
        assertTrue(risposta.headers().firstValue("Location").orElse("").endsWith("/login"));
    }
}