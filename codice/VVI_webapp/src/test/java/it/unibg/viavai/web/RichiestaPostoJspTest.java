package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.BookingStatus;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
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
 * Prova la richiesta di un posto (FUN.10) dalla pagina di dettaglio di un passaggio, con un server vero e con
 * un browser finto che si ricorda i cookie, come PrenotazioniJspTest.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RichiestaPostoJspTest {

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

    /** Invia una form. I campi sono una lista perché i giorni scelti hanno tutti lo stesso nome. */
    private HttpResponse<String> invia(String indirizzo, List<Map.Entry<String, String>> campi) throws Exception {
        String corpo = campi.stream()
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
        assertEquals(302, invia("/login", List.of(Map.entry("email", email), Map.entry("password", PASSWORD),
                Map.entry("_csrf", token))).statusCode());
    }

    private User registra(String email, Role ruolo) {
        return userService.register(new User("Anna", "Bianchi", email, passwordEncoder.encode(PASSWORD)), ruolo);
    }

    /** Pubblica un passaggio del lunedì e del mercoledì con i posti richiesti, di un nuovo conducente. */
    private Ride pubblica(String emailConducente, String targa, int posti) {
        DriverRole guida = (DriverRole) registra(emailConducente, new DriverRole()).getRole();
        Vehicle auto = new Vehicle("Fiat Panda", targa, 5);
        userService.addVehicle(guida, auto);
        return rideService.publishRide(new RideBuilder()
                .driver(guida)
                .vehicle(auto)
                .route(new Zone("Treviglio"), new Zone("Romano di Lombardia"))
                .schedule(LocalTime.of(8, 0), Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
                .offeredSeats(posti)
                .price(new BigDecimal("0.20"))
                .build());
    }

    private PassengerRole passeggero(String email) {
        return (PassengerRole) registra(email, new PassengerRole()).getRole();
    }

    private HttpResponse<String> chiedi(Ride passaggio, String token, String... giorni) throws Exception {
        List<Map.Entry<String, String>> campi = new ArrayList<>();
        campi.add(Map.entry("ride", String.valueOf(passaggio.getId())));
        for (String giorno : giorni) {
            campi.add(Map.entry("days", giorno));
        }
        campi.add(Map.entry("_csrf", token));
        return invia("/prenotazioni/nuova", campi);
    }

    private static String dettaglio(Ride passaggio) {
        return "/passaggi/dettaglio/" + passaggio.getId();
    }

    @Test
    void ilPasseggeroChiedeUnPostoPerIGiorniSceltiEVedeLaConferma() throws Exception {
        Ride passaggio = pubblica("chiedi.guida1@example.com", "CH001AA", 2);
        PassengerRole chi = passeggero("chiedi.posto1@example.com");
        accedi("chiedi.posto1@example.com");
        HttpResponse<String> pagina = apri(dettaglio(passaggio));
        assertTrue(pagina.body().contains("action=\"/prenotazioni/nuova\""));
        assertTrue(pagina.body().contains("value=\"MONDAY\" checked"));
        assertTrue(pagina.body().contains("value=\"WEDNESDAY\" checked"));

        HttpResponse<String> risposta = chiedi(passaggio, tokenCsrfDi(pagina), "MONDAY");

        assertEquals(302, risposta.statusCode());
        assertTrue(risposta.headers().firstValue("Location").orElse("").endsWith("/prenotazioni/inviata"));
        List<Booking> prenotazioni = bookingService.getBookingsForPassenger(chi);
        assertEquals(1, prenotazioni.size());
        assertEquals(BookingStatus.REQUESTED, prenotazioni.get(0).getStatus());
        assertEquals(Set.of(DayOfWeek.MONDAY), prenotazioni.get(0).getDays());
        String conferma = apri("/prenotazioni/inviata").body();
        assertTrue(conferma.contains("Richiesta inviata."));
        assertTrue(conferma.contains("Treviglio - Romano di Lombardia - 08:00"));
        assertTrue(conferma.contains("luned\u00ec"));
        assertFalse(conferma.contains("mercoled\u00ec"));
    }

    @Test
    void senzaGiorniNonSiCreaNiente() throws Exception {
        Ride passaggio = pubblica("chiedi.guida2@example.com", "CH002AA", 2);
        PassengerRole chi = passeggero("chiedi.posto2@example.com");
        accedi("chiedi.posto2@example.com");
        String token = tokenCsrfDi(apri(dettaglio(passaggio)));

        HttpResponse<String> risposta = chiedi(passaggio, token);

        assertEquals(302, risposta.statusCode());
        assertTrue(bookingService.getBookingsForPassenger(chi).isEmpty());
        assertTrue(apri(dettaglio(passaggio) + "?noDays").body().contains("Scegli almeno un giorno."));
    }

    @Test
    void seIPostiSonoFinitiSiVedeUnErroreENonSiCreaNiente() throws Exception {
        Ride passaggio = pubblica("chiedi.guida3@example.com", "CH003AA", 1);
        PassengerRole chi = passeggero("chiedi.posto3@example.com");
        accedi("chiedi.posto3@example.com");
        String token = tokenCsrfDi(apri(dettaglio(passaggio)));
        Booking altro = bookingService.requestSeat(passaggio, passeggero("chiedi.primo3@example.com"),
                Set.of(DayOfWeek.MONDAY));
        bookingService.accept(altro);

        HttpResponse<String> risposta = chiedi(passaggio, token, "MONDAY");

        assertEquals(302, risposta.statusCode());
        assertTrue(risposta.headers().firstValue("Location").orElse("").endsWith("?noSeats"));
        assertTrue(bookingService.getBookingsForPassenger(chi).isEmpty());
        assertTrue(apri(dettaglio(passaggio) + "?noSeats").body().contains("I posti sono finiti"));
        String pagina = apri(dettaglio(passaggio)).body();
        assertTrue(pagina.contains("Non ci sono posti liberi."));
        assertFalse(pagina.contains("action=\"/prenotazioni/nuova\""));
    }

    @Test
    void loStessoPassaggioNonSiChiedeDueVolte() throws Exception {
        Ride passaggio = pubblica("chiedi.guida4@example.com", "CH004AA", 3);
        PassengerRole chi = passeggero("chiedi.posto4@example.com");
        accedi("chiedi.posto4@example.com");
        String token = tokenCsrfDi(apri(dettaglio(passaggio)));
        chiedi(passaggio, token, "MONDAY");

        HttpResponse<String> risposta = chiedi(passaggio, token, "WEDNESDAY");

        assertTrue(risposta.headers().firstValue("Location").orElse("").endsWith("?alreadyRequested"));
        assertEquals(1, bookingService.getBookingsForPassenger(chi).size());
        assertTrue(apri(dettaglio(passaggio) + "?alreadyRequested").body()
                .contains("una richiesta o una prenotazione per questo passaggio"));
    }

    @Test
    void ilVisitatoreDeveAccedereEIlConducenteNonHaLaForm() throws Exception {
        Ride passaggio = pubblica("chiedi.guida5@example.com", "CH005AA", 2);

        String visitatore = apri(dettaglio(passaggio)).body();
        assertTrue(visitatore.contains("Accedi come passeggero per chiedere un posto"));
        assertFalse(visitatore.contains("action=\"/prenotazioni/nuova\""));
        HttpResponse<String> senzaAccesso = chiedi(passaggio, tokenCsrfDi(apri("/login")), "MONDAY");
        assertEquals(302, senzaAccesso.statusCode());
        assertTrue(senzaAccesso.headers().firstValue("Location").orElse("").endsWith("/login"));

        accedi("chiedi.guida5@example.com");
        String conducente = apri(dettaglio(passaggio)).body();
        assertFalse(conducente.contains("action=\"/prenotazioni/nuova\""));
        assertFalse(conducente.contains("Accedi come passeggero"));
        assertEquals(403, chiedi(passaggio, tokenCsrfDi(apri("/")), "MONDAY").statusCode());
        assertTrue(bookingService.getBookingsForRide(passaggio).isEmpty());
    }

    @Test
    void unPassaggioAnnullatoNonSiPuoChiedere() throws Exception {
        Ride passaggio = pubblica("chiedi.guida6@example.com", "CH006AA", 2);
        passeggero("chiedi.posto6@example.com");
        accedi("chiedi.posto6@example.com");
        String token = tokenCsrfDi(apri(dettaglio(passaggio)));
        rideService.cancelRide(passaggio);

        assertEquals(404, chiedi(passaggio, token, "MONDAY").statusCode());
        assertTrue(bookingService.getBookingsForRide(passaggio).isEmpty());
    }

    @Test
    void laFormELaConfermaSonoAncheInInglese() throws Exception {
        Ride passaggio = pubblica("chiedi.guida7@example.com", "CH007AA", 2);
        passeggero("chiedi.posto7@example.com");
        accedi("chiedi.posto7@example.com");

        HttpResponse<String> pagina = apri(dettaglio(passaggio) + "?lang=en");
        assertTrue(pagina.body().contains("Request a seat"));
        assertTrue(pagina.body().contains("Monday"));
        chiedi(passaggio, tokenCsrfDi(pagina), "MONDAY", "WEDNESDAY");

        String conferma = apri("/prenotazioni/inviata").body();
        assertTrue(conferma.contains("Request sent."));
        assertTrue(conferma.contains("Monday, Wednesday"));
    }
}