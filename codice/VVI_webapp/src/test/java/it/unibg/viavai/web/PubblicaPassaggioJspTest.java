package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Prova la pagina «Pubblica un passaggio» (FUN.5-FUN.8, GUI.4-GUI.6, GUI.12), con un server vero e gli
 * account di prova di DemoDataLoader.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PubblicaPassaggioJspTest {

    private static final Pattern TOKEN_CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    @LocalServerPort
    private int porta;

    @Autowired
    private RideService rideService;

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

    /** Invia una form con il token CSRF della pagina indicata. I campi sono coppie: nome, valore. */
    private HttpResponse<String> invia(String indirizzo, String... campi) throws Exception {
        Matcher token = TOKEN_CSRF.matcher(apri(indirizzo).body());
        assertTrue(token.find(), "la pagina non ha il token CSRF");
        StringBuilder corpo = new StringBuilder("_csrf=" + codifica(token.group(1)));
        for (int i = 0; i < campi.length; i += 2) {
            corpo.append('&').append(campi[i]).append('=').append(codifica(campi[i + 1]));
        }
        HttpRequest richiesta = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + indirizzo))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(corpo.toString()))
                .build();
        return browser.send(richiesta, HttpResponse.BodyHandlers.ofString());
    }

    private static String codifica(String testo) {
        return URLEncoder.encode(testo, StandardCharsets.UTF_8);
    }

    private void accedi(String email) throws Exception {
        apriUnBrowserCheRicordaICookie();
        assertEquals(302, invia("/login", "email", email, "password", DemoDataLoader.DEMO_PASSWORD).statusCode());
    }

    /** Il prezzo massimo per 3 posti offerti. */
    private BigDecimal massimo(String da, String a) {
        return rideService.maxPrice(new Zone(da), new Zone(a), 3);
    }

    @Test
    void laPaginaESoloPerIConducenti() throws Exception {
        assertEquals(302, apri("/passaggi/nuovo").statusCode());

        accedi(DemoDataLoader.PASSENGER_EMAIL);
        assertEquals(403, apri("/passaggi/nuovo").statusCode());

        accedi(DemoDataLoader.DRIVER_EMAIL);
        HttpResponse<String> pagina = apri("/passaggi/nuovo");
        assertEquals(200, pagina.statusCode());
        assertTrue(pagina.body().contains("Fiat Panda - DEMO001"));
        assertTrue(pagina.body().contains(">Ponte San Pietro</option>"));
        assertTrue(pagina.body().contains("luned\u00ec"));
    }

    @Test
    void ilPrezzoMassimoArrivaMentreSiCompila() throws Exception {
        accedi(DemoDataLoader.DRIVER_EMAIL);
        NumberFormat italiano = NumberFormat.getNumberInstance(Locale.ITALIAN);
        italiano.setMinimumFractionDigits(2);

        assertEquals(italiano.format(massimo("Dalmine", "Zogno")),
                apri("/passaggi/nuovo/massimo?from=Dalmine&to=Zogno&seats=3").body());
        assertEquals("", apri("/passaggi/nuovo/massimo?from=Dalmine&to=&seats=3").body());
    }

    @Test
    void unPassaggioValidoVienePubblicato() throws Exception {
        accedi(DemoDataLoader.DRIVER_EMAIL);

        HttpResponse<String> risposta = invia("/passaggi/nuovo",
                "vehicle", "0", "from", "Dalmine", "to", "Zogno", "time", "08:15", "days", "MONDAY",
                "days", "FRIDAY", "seats", "3", "price", massimo("Dalmine", "Zogno").toPlainString(),
                "meetingPoint", "Davanti al municipio");

        assertEquals(302, risposta.statusCode());
        assertTrue(risposta.headers().firstValue("Location").orElse("").endsWith("/passaggi/pubblicato"));
        String conferma = apri("/passaggi/pubblicato").body();
        assertTrue(conferma.contains("Dalmine - Zogno"));
        assertTrue(conferma.contains("luned\u00ec, venerd\u00ec"));
        List<Ride> trovati = rideService.search(new Zone("Dalmine"), new Zone("Zogno"), DayOfWeek.FRIDAY,
                LocalTime.of(8, 0));
        assertEquals("Davanti al municipio", trovati.get(0).getMeetingPoint());
    }

    @Test
    void unPrezzoTroppoAltoVieneRifiutatoEIDatiRestano() throws Exception {
        accedi(DemoDataLoader.DRIVER_EMAIL);
        String troppo = massimo("Albino", "Clusone").add(new BigDecimal("0.01")).toPlainString();

        HttpResponse<String> risposta = invia("/passaggi/nuovo",
                "vehicle", "0", "from", "Albino", "to", "Clusone", "time", "18:00", "days", "TUESDAY",
                "seats", "3", "price", troppo, "meetingPoint", "Davanti alla biblioteca");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("supera il massimo consentito"));
        assertTrue(risposta.body().contains("value=\"Davanti alla biblioteca\""));
        assertTrue(risposta.body().contains("value=\"TUESDAY\" checked"));
        assertTrue(rideService.search(new Zone("Albino"), new Zone("Clusone"), DayOfWeek.TUESDAY,
                LocalTime.MIN).isEmpty());
    }

    @Test
    void unaFormVuotaMostraGliErrori() throws Exception {
        accedi(DemoDataLoader.DRIVER_EMAIL);

        HttpResponse<String> risposta = invia("/passaggi/nuovo");

        assertEquals(200, risposta.statusCode());
        for (String errore : List.of("Scegli uno dei tuoi veicoli.", "Scegli almeno un giorno della settimana.",
                "Scrivi il prezzo")) {
            assertTrue(risposta.body().contains(errore), errore);
        }
    }
}