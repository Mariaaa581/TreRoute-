package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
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
 * Prova la pagina JSP «I miei veicoli» con un server vero (Tomcat acceso su una porta a caso) e con un
 * browser finto che si ricorda i cookie, perché MockMvc le pagine JSP non le apre davvero.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class VeicoliJspTest {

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

    private void registraEAccedi(String email, Role ruolo) throws Exception {
        userService.register(new User("Anna", "Bianchi", email, passwordEncoder.encode(PASSWORD)), ruolo);
        HttpResponse<String> paginaDiAccesso = apri("/login");
        HttpResponse<String> risposta = invia("/login",
                Map.of("email", email, "password", PASSWORD, "_csrf", tokenCsrfDi(paginaDiAccesso)));
        assertEquals(302, risposta.statusCode());
    }

    @Test
    void ilConducenteAggiungeUnVeicoloELoVedeNellElenco() throws Exception {
        registraEAccedi("pagina.veicoli@example.com", new DriverRole());
        HttpResponse<String> vuota = apri("/veicoli");
        assertEquals(200, vuota.statusCode());
        assertTrue(vuota.body().contains("Non hai ancora registrato veicoli."));

        HttpResponse<String> risposta = invia("/veicoli",
                Map.of("model", "Fiat Panda", "plate", "ab123cd", "seats", "5", "_csrf", tokenCsrfDi(vuota)));

        assertEquals(302, risposta.statusCode());
        HttpResponse<String> piena = apri("/veicoli?added");
        assertTrue(piena.body().contains("Veicolo aggiunto."));
        assertTrue(piena.body().contains("Fiat Panda - AB123CD"));
        assertFalse(piena.body().contains("Non hai ancora registrato veicoli."));
    }

    @Test
    void conUnErroreQuelloCheSiEraScrittoRestaNellaForm() throws Exception {
        registraEAccedi("errore.veicoli@example.com", new DriverRole());
        String token = tokenCsrfDi(apri("/veicoli"));

        HttpResponse<String> risposta = invia("/veicoli",
                Map.of("model", "<b>Panda</b>", "plate", "AB123CD", "seats", "1", "_csrf", token));

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("I posti sono un numero da 2 a 9"));
        assertTrue(risposta.body().contains("value=\"AB123CD\""));
        // quello che scrive l'utente non diventa mai codice della pagina
        assertFalse(risposta.body().contains("<b>Panda</b>"));
        assertTrue(risposta.body().contains("&lt;b&gt;Panda&lt;/b&gt;"));
    }

    @Test
    void laPaginaEAncheInInglese() throws Exception {
        registraEAccedi("inglese.veicoli@example.com", new DriverRole());

        HttpResponse<String> risposta = apri("/veicoli?lang=en");

        assertTrue(risposta.body().contains("My vehicles"));
        assertTrue(risposta.body().contains("You have not added any vehicle yet."));
    }

    @Test
    void soloIlConducenteHaIlCollegamentoNellaPaginaIniziale() throws Exception {
        registraEAccedi("collegamento.veicoli@example.com", new DriverRole());

        assertTrue(apri("/").body().contains("href=\"/veicoli\""));
    }

    @Test
    void ilPasseggeroNonVedeIlCollegamentoENonApreLaPagina() throws Exception {
        registraEAccedi("senza.veicoli@example.com", new PassengerRole());

        assertFalse(apri("/").body().contains("href=\"/veicoli\""));
        assertEquals(403, apri("/veicoli").statusCode());
    }
}