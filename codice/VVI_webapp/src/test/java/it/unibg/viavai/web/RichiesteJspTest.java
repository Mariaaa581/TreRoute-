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
import java.util.ArrayList;
import java.util.List;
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
 * Prova la pagina JSP «Richieste» del conducente con un server vero e con un browser finto che si ricorda i
 * cookie, come PrenotazioniJspTest.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RichiesteJspTest {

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

    /** Pubblica un passaggio di un conducente nuovo e fa chiedere un posto a ognuno dei passeggeri. */
    private List<Booking> chiediDeiPosti(String emailConducente, String targa, int posti, String... passeggeri) {
        DriverRole guida = (DriverRole) registra(emailConducente, new DriverRole()).getRole();
        Vehicle auto = new Vehicle("Fiat Panda", targa, 5);
        userService.addVehicle(guida, auto);
        Ride passaggio = new RideBuilder()
                .driver(guida)
                .vehicle(auto)
                .route(new Zone("Seriate"), new Zone("Dalmine"))
                .schedule(LocalTime.of(8, 0), Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
                .offeredSeats(posti)
                .price(new BigDecimal("1.00"))
                .build();
        List<Booking> richieste = new ArrayList<>();
        for (String email : passeggeri) {
            PassengerRole passeggero = (PassengerRole) registra(email, new PassengerRole()).getRole();
            richieste.add(bookingService.requestSeat(passaggio, passeggero,
                    Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)));
        }
        return richieste;
    }

    private HttpResponse<String> decidi(String azione, Booking richiesta) throws Exception {
        String token = tokenCsrfDi(apri("/richieste"));
        return invia("/richieste/" + azione, Map.of("id", String.valueOf(richiesta.getId()), "_csrf", token));
    }

    private static String destinazione(HttpResponse<String> risposta) {
        assertEquals(302, risposta.statusCode());
        return risposta.headers().firstValue("Location").orElseThrow();
    }

    @Test
    void ilConducenteSenzaRichiesteVedeUnMessaggio() throws Exception {
        registra("richieste.nessuna@example.com", new DriverRole());
        accedi("richieste.nessuna@example.com");

        HttpResponse<String> pagina = apri("/richieste");

        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Non ci sono richieste in attesa."));
    }

    @Test
    void ilConducenteVedeLaRichiestaELaAccetta() throws Exception {
        Booking richiesta = chiediDeiPosti("richieste.accetta@example.com", "RI001AA", 2,
                "richieste.posto1@example.com").get(0);
        accedi("richieste.accetta@example.com");
        HttpResponse<String> prima = apri("/richieste");
        assertTrue(prima.body().contains("Seriate - Dalmine - 08:00"));
        assertTrue(prima.body().contains("luned\u00ec, mercoled\u00ec"));
        assertTrue(prima.body().contains("Posti liberi: 2"));

        HttpResponse<String> risposta = decidi("accetta", richiesta);

        assertTrue(destinazione(risposta).endsWith("/richieste?accepted"));
        assertEquals(BookingStatus.CONFIRMED, richiesta.getStatus());
        assertEquals(1, richiesta.getRide().getFreeSeats());
        String dopo = apri("/richieste?accepted").body();
        assertTrue(dopo.contains("Richiesta accettata."));
        assertTrue(dopo.contains("Non ci sono richieste in attesa."));
    }

    @Test
    void ilConducenteRifiutaLaRichiesta() throws Exception {
        Booking richiesta = chiediDeiPosti("richieste.rifiuta@example.com", "RI002AA", 2,
                "richieste.posto2@example.com").get(0);
        accedi("richieste.rifiuta@example.com");

        HttpResponse<String> risposta = decidi("rifiuta", richiesta);

        assertTrue(destinazione(risposta).endsWith("/richieste?rejected"));
        assertEquals(BookingStatus.REJECTED, richiesta.getStatus());
        assertEquals(2, richiesta.getRide().getFreeSeats());
    }

    @Test
    void conIPostiFinitiLaRichiestaRestaInAttesa() throws Exception {
        List<Booking> richieste = chiediDeiPosti("richieste.pieno@example.com", "RI003AA", 1,
                "richieste.posto3@example.com", "richieste.posto4@example.com");
        accedi("richieste.pieno@example.com");
        decidi("accetta", richieste.get(0));

        HttpResponse<String> risposta = decidi("accetta", richieste.get(1));

        assertTrue(destinazione(risposta).endsWith("/richieste?full"));
        assertEquals(BookingStatus.REQUESTED, richieste.get(1).getStatus());
        assertTrue(apri("/richieste?full").body().contains("I posti sono finiti"));
    }

    @Test
    void unaRichiestaGiaDecisaNonCambiaPiu() throws Exception {
        Booking richiesta = chiediDeiPosti("richieste.doppia@example.com", "RI004AA", 2,
                "richieste.posto5@example.com").get(0);
        accedi("richieste.doppia@example.com");
        String token = tokenCsrfDi(apri("/richieste"));
        Map<String, String> campi = Map.of("id", String.valueOf(richiesta.getId()), "_csrf", token);
        invia("/richieste/accetta", campi);

        HttpResponse<String> risposta = invia("/richieste/rifiuta", campi);

        assertTrue(destinazione(risposta).endsWith("/richieste?notPending"));
        assertEquals(BookingStatus.CONFIRMED, richiesta.getStatus());
    }

    @Test
    void unAltroConducenteNonPuoDecidere() throws Exception {
        Booking richiesta = chiediDeiPosti("richieste.titolare@example.com", "RI005AA", 2,
                "richieste.posto6@example.com").get(0);
        chiediDeiPosti("richieste.estraneo@example.com", "RI006AA", 2, "richieste.posto7@example.com");
        accedi("richieste.estraneo@example.com");

        HttpResponse<String> risposta = decidi("accetta", richiesta);

        assertEquals(404, risposta.statusCode());
        assertEquals(BookingStatus.REQUESTED, richiesta.getStatus());
    }

    @Test
    void ilPasseggeroNonEntraNellaPagina() throws Exception {
        registra("richieste.passeggero@example.com", new PassengerRole());
        accedi("richieste.passeggero@example.com");

        assertEquals(403, apri("/richieste").statusCode());
    }

    @Test
    void ilConducenteVedeIlNomeDiChiChiede() throws Exception {
        Booking prima = chiediDeiPosti("richieste.nome@example.com", "RI007AA", 2,
                "richieste.posto8@example.com").get(0);
        User luca = userService.register(new User("Luca", "Verdi", "richieste.luca@example.com",
                passwordEncoder.encode(PASSWORD)), new PassengerRole());
        bookingService.requestSeat(prima.getRide(), (PassengerRole) luca.getRole(), Set.of(DayOfWeek.MONDAY));
        accedi("richieste.nome@example.com");

        String pagina = apri("/richieste").body();

        assertTrue(pagina.contains("Richiesta di: Anna Bianchi"));
        assertTrue(pagina.contains("Richiesta di: Luca Verdi"));
    }

    @Test
    void soloIlMenuDelConducentePortaAllaPubblicazione() throws Exception {
        registra("richieste.menu@example.com", new DriverRole());
        registra("richieste.menu.passeggero@example.com", new PassengerRole());

        accedi("richieste.menu@example.com");
        assertTrue(apri("/").body().contains("href=\"/passaggi/nuovo\""));

        accedi("richieste.menu.passeggero@example.com");
        assertFalse(apri("/").body().contains("href=\"/passaggi/nuovo\""));
    }

    @Test
    void laPaginaSiLeggeAncheInInglese() throws Exception {
        registra("richieste.english@example.com", new DriverRole());
        accedi("richieste.english@example.com");

        HttpResponse<String> pagina = apri("/richieste?lang=en");

        assertTrue(pagina.body().contains("Pending requests"));
        assertTrue(pagina.body().contains("There are no pending requests."));
    }
}