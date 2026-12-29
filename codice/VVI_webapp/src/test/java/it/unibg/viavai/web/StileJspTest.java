package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Prova lo stile, il menu e la prima pagina (GUI.2 e GUI.3), con un server vero e gli account di prova
 * di DemoDataLoader.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StileJspTest {

    private static final Pattern TOKEN_CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");

    private static final String STILE = "href=\"/css/style.css\"";

    @LocalServerPort
    private int porta;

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
        String corpo = Map.of("email", email, "password", DemoDataLoader.DEMO_PASSWORD, "_csrf", token.group(1))
                .entrySet().stream()
                .map(campo -> campo.getKey() + "=" + URLEncoder.encode(campo.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest richiesta = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + "/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(corpo))
                .build();
        assertEquals(302, browser.send(richiesta, HttpResponse.BodyHandlers.ofString()).statusCode());
    }

    @Test
    void ilFoglioDiStileSiScaricaSenzaAccedere() throws Exception {
        HttpResponse<String> stile = apri("/css/style.css");

        assertEquals(200, stile.statusCode());
        assertTrue(stile.headers().firstValue("Content-Type").orElse("").startsWith("text/css"));
        assertTrue(stile.body().contains("max-width"));
    }

    @Test
    void lePagineUsanoLoStile() throws Exception {
        for (String indirizzo : List.of("/", "/login", "/registrazione")) {
            assertTrue(apri(indirizzo).body().contains(STILE), indirizzo);
        }
        accedi(DemoDataLoader.PASSENGER_EMAIL);
        for (String indirizzo : List.of("/notifiche", "/prenotazioni")) {
            assertTrue(apri(indirizzo).body().contains(STILE), indirizzo);
        }
        accedi(DemoDataLoader.DRIVER_EMAIL);
        assertTrue(apri("/veicoli").body().contains(STILE));
    }

    @Test
    void ilMenuCeSoloDopoLAccessoECambiaConIlRuolo() throws Exception {
        assertFalse(apri("/").body().contains("<nav>"));

        accedi(DemoDataLoader.PASSENGER_EMAIL);
        String passeggero = apri("/notifiche").body();
        assertTrue(passeggero.contains("<nav>"));
        assertTrue(passeggero.contains("href=\"/prenotazioni\""));
        assertFalse(passeggero.contains("href=\"/veicoli\""));

        accedi(DemoDataLoader.DRIVER_EMAIL);
        String conducente = apri("/notifiche").body();
        assertTrue(conducente.contains("href=\"/veicoli\""));
        assertFalse(conducente.contains("href=\"/prenotazioni\""));
    }

    @Test
    void laPrimaPaginaPresentaViavaiInDueLingue() throws Exception {
        assertTrue(apri("/").body().contains("il tragitto di ogni giorno"));
        assertTrue(apri("/?lang=en").body().contains("your daily commute"));
    }
}