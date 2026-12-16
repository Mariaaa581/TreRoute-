package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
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
 * Prova le pagine JSP di registrazione, accesso e uscita con un server vero (Tomcat acceso su una porta
 * a caso) e con un browser finto che si ricorda i cookie, come il browser di un utente (requisiti FUN.1,
 * FUN.2, FUN.3, GUI.3 e NFR.4). MockMvc le pagine JSP non le apre davvero.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RegistrazioneJspTest {

    private static final Pattern TOKEN_CSRF = Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"");
    private static final String PASSWORD = "segreta123";

    @LocalServerPort
    private int porta;

    @Autowired
    private UserService userService;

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

    private String dove(HttpResponse<String> risposta) {
        return risposta.headers().firstValue("Location").orElse("");
    }

    private void registraEAccedi(String email) throws Exception {
        userService.register(new User("Anna", "Bianchi", email, passwordEncoder.encode(PASSWORD)),
                new PassengerRole());
        HttpResponse<String> paginaDiAccesso = apri("/login");
        HttpResponse<String> risposta = invia("/login",
                Map.of("email", email, "password", PASSWORD, "_csrf", tokenCsrfDi(paginaDiAccesso)));
        assertEquals(302, risposta.statusCode());
    }

    // la pagina di registrazione (FUN.1 e FUN.2)

    @Test
    void laPaginaDiRegistrazioneSiVedeConLaForm() throws Exception {
        HttpResponse<String> risposta = apri("/registrazione");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("name=\"firstName\""));
        assertTrue(risposta.body().contains("name=\"lastName\""));
        assertTrue(risposta.body().contains("name=\"email\""));
        assertTrue(risposta.body().contains("name=\"password\""));
        assertTrue(risposta.body().contains("name=\"role\" value=\"driver\""));
        assertTrue(risposta.body().contains("name=\"role\" value=\"passenger\""));
        assertTrue(risposta.body().contains("name=\"_csrf\""));
    }

    @Test
    void conUnErroreLaPaginaMostraIMessaggiELaScelta() throws Exception {
        HttpResponse<String> form = apri("/registrazione");

        HttpResponse<String> risposta = invia("/registrazione", Map.of(
                "firstName", "", "lastName", "Bianchi", "email", "anna@example.com",
                "password", PASSWORD, "role", "passenger", "_csrf", tokenCsrfDi(form)));

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("Scrivi il nome."));
        assertTrue(risposta.body().contains("value=\"Bianchi\""));
        assertTrue(risposta.body().contains("value=\"anna@example.com\""));
        assertTrue(risposta.body().contains("value=\"passenger\" checked"));
        assertFalse(risposta.body().contains("value=\"driver\" checked"));
        assertFalse(risposta.body().contains(PASSWORD));
    }

    @Test
    void iDatiScrittiNellaFormNonVengonoLettiComeHtml() throws Exception {
        HttpResponse<String> form = apri("/registrazione");

        HttpResponse<String> risposta = invia("/registrazione", Map.of(
                "firstName", "<b>Anna</b>", "lastName", "Bianchi", "email", "\"><script>x()</script>",
                "password", PASSWORD, "role", "driver", "_csrf", tokenCsrfDi(form)));

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("&lt;b&gt;Anna&lt;/b&gt;"));
        assertTrue(risposta.body().contains("&lt;script&gt;x()&lt;/script&gt;"));
        assertFalse(risposta.body().contains("<b>Anna</b>"));
        assertFalse(risposta.body().contains("<script>x()</script>"));
    }

    @Test
    void dopoLaRegistrazioneLaPaginaDiAccessoDiceCheSiPuoAccedere() throws Exception {
        HttpResponse<String> form = apri("/registrazione");

        HttpResponse<String> risposta = invia("/registrazione", Map.of(
                "firstName", "Anna", "lastName", "Bianchi", "email", "jsp-nuova@example.com",
                "password", PASSWORD, "role", "driver", "_csrf", tokenCsrfDi(form)));

        assertEquals(302, risposta.statusCode());
        assertTrue(dove(risposta).endsWith("/login?registered"));
        HttpResponse<String> paginaDiAccesso = apri("/login?registered");
        assertTrue(paginaDiAccesso.body().contains("Registrazione completata: ora puoi accedere."));
        assertEquals(302, invia("/login", Map.of("email", "jsp-nuova@example.com", "password", PASSWORD,
                "_csrf", tokenCsrfDi(paginaDiAccesso))).statusCode());
    }

    // la pagina iniziale e l'uscita (GUI.3, FUN.3)

    @Test
    void ilVisitatoreVedeNellaPaginaInizialeICollegamentiAllaRegistrazioneEAllAccesso() throws Exception {
        HttpResponse<String> risposta = apri("/");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("href=\"/registrazione\""));
        assertTrue(risposta.body().contains("href=\"/login\""));
        assertFalse(risposta.body().contains("/logout"));
    }

    @Test
    void laPaginaDiAccessoHaIlCollegamentoAllaRegistrazione() throws Exception {
        HttpResponse<String> risposta = apri("/login");

        assertTrue(risposta.body().contains("Non hai un account?"));
        assertTrue(risposta.body().contains("/registrazione"));
    }

    @Test
    void chiHaFattoLAccessoVedeLaSuaEmailEIlPulsanteEsci() throws Exception {
        registraEAccedi("jsp-accesso@example.com");

        HttpResponse<String> risposta = apri("/");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("Hai fatto l'accesso come jsp-accesso@example.com."));
        assertTrue(risposta.body().contains("action=\"/logout\""));
        assertTrue(risposta.body().contains("Esci"));
        assertFalse(risposta.body().contains("href=\"/registrazione\""));
    }

    @Test
    void conIlPulsanteEsciSiTornaAllaPaginaDiAccessoESiPerdeLAccesso() throws Exception {
        registraEAccedi("jsp-uscita@example.com");
        String token = tokenCsrfDi(apri("/"));

        HttpResponse<String> uscita = invia("/logout", Map.of("_csrf", token));

        assertEquals(302, uscita.statusCode());
        assertTrue(dove(uscita).endsWith("/login?logout"));
        assertTrue(apri("/login?logout").body().contains("Disconnessione effettuata."));
        HttpResponse<String> paginaRiservata = apri("/prenotazioni");
        assertEquals(302, paginaRiservata.statusCode());
        assertTrue(dove(paginaRiservata).endsWith("/login"));
    }
}