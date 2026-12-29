package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.BookingStatus;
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
 * Prova la pagina JSP «Le mie prenotazioni» con un server vero e con un browser finto che si ricorda i cookie,
 * come VeicoliJspTest.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PrenotazioniJspTest {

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
                .schedule(LocalTime.of(8, 0), Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
                .offeredSeats(2)
                .price(new BigDecimal("1.00"))
                .build();
        return bookingService.requestSeat(passaggio, (PassengerRole) passeggero.getRole(),
                Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY));
    }

    @Test
    void chiNonHaPrenotazioniVedeUnMessaggio() throws Exception {
        registra("nessuna.prenotazione@example.com", new PassengerRole());
        accedi("nessuna.prenotazione@example.com");

        HttpResponse<String> pagina = apri("/prenotazioni");

        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Non hai prenotazioni."));
    }

    @Test
    void ilPasseggeroVedeLaPrenotazioneELaAnnulla() throws Exception {
        Booking richiesta = chiediUnPosto("guida.annulla@example.com", "PR001AA", "posto.annulla@example.com");
        accedi("posto.annulla@example.com");
        HttpResponse<String> prima = apri("/prenotazioni");
        assertTrue(prima.body().contains("Seriate - Dalmine - 08:00"));
        assertTrue(prima.body().contains("luned\u00ec, mercoled\u00ec"));
        assertTrue(prima.body().contains("<strong>Richiesta</strong>"));

        HttpResponse<String> risposta = invia("/prenotazioni/annulla",
                Map.of("id", String.valueOf(richiesta.getId()), "_csrf", tokenCsrfDi(prima)));

        assertEquals(302, risposta.statusCode());
        assertEquals(BookingStatus.CANCELLED, richiesta.getStatus());
        String dopo = apri("/prenotazioni?cancelled").body();
        assertTrue(dopo.contains("Prenotazione annullata."));
        assertTrue(dopo.contains("<strong>Annullata</strong>"));
        assertFalse(dopo.contains("action=\"/prenotazioni/annulla\""));
    }

    @Test
    void unaPrenotazioneGiaChiusaNonSiAnnulla() throws Exception {
        Booking richiesta = chiediUnPosto("guida.chiusa@example.com", "PR002AA", "posto.chiuso@example.com");
        accedi("posto.chiuso@example.com");
        String token = tokenCsrfDi(apri("/prenotazioni"));
        bookingService.reject(richiesta);

        HttpResponse<String> risposta = invia("/prenotazioni/annulla",
                Map.of("id", String.valueOf(richiesta.getId()), "_csrf", token));

        assertEquals(302, risposta.statusCode());
        assertEquals(BookingStatus.REJECTED, richiesta.getStatus());
        assertTrue(apri("/prenotazioni?notCancelled").body().contains("non si pu\u00f2 pi\u00f9 annullare"));
    }

    @Test
    void nessunoAnnullaLaPrenotazioneDiUnAltro() throws Exception {
        Booking richiesta = chiediUnPosto("guida.altrui@example.com", "PR003AA", "posto.altrui@example.com");
        registra("estraneo.prenotazioni@example.com", new PassengerRole());
        accedi("estraneo.prenotazioni@example.com");

        HttpResponse<String> risposta = invia("/prenotazioni/annulla",
                Map.of("id", String.valueOf(richiesta.getId()), "_csrf", tokenCsrfDi(apri("/"))));

        assertEquals(404, risposta.statusCode());
        assertEquals(BookingStatus.REQUESTED, richiesta.getStatus());
    }

    @Test
    void laPaginaEAncheInInglese() throws Exception {
        chiediUnPosto("guida.english@example.com", "PR004AA", "posto.english@example.com");
        accedi("posto.english@example.com");

        String pagina = apri("/prenotazioni?lang=en").body();

        assertTrue(pagina.contains("My bookings"));
        assertTrue(pagina.contains("Monday, Wednesday"));
        assertTrue(pagina.contains("<strong>Requested</strong>"));
    }

    @Test
    void soloIlPasseggeroHaIlCollegamentoEApreLaPagina() throws Exception {
        registra("link.passeggero@example.com", new PassengerRole());
        registra("link.conducente@example.com", new DriverRole());

        accedi("link.passeggero@example.com");
        assertTrue(apri("/").body().contains("href=\"/prenotazioni\""));

        accedi("link.conducente@example.com");
        assertFalse(apri("/").body().contains("href=\"/prenotazioni\""));
        assertEquals(403, apri("/prenotazioni").statusCode());
    }
}