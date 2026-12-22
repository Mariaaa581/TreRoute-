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
import java.util.List;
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
 * Prova il cambio di lingua tra italiano e inglese (requisito GUI.1) con un server vero (Tomcat acceso su una
 * porta a caso) e con un browser finto che si ricorda i cookie. Senza una scelta le pagine sono in italiano,
 * anche se il browser chiede l'inglese; con ?lang=en diventano inglesi e la scelta resta anche nelle altre
 * pagine; una lingua che non c'è usa l'italiano. MockMvc le pagine JSP non le apre davvero.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LinguaTest {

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
        return apri(indirizzo, null);
    }

    private HttpResponse<String> apri(String indirizzo, String lingueChieste) throws Exception {
        HttpRequest.Builder richiesta =
                HttpRequest.newBuilder(URI.create("http://localhost:" + porta + indirizzo)).GET();
        if (lingueChieste != null) {
            richiesta.header("Accept-Language", lingueChieste);
        }
        return browser.send(richiesta.build(), HttpResponse.BodyHandlers.ofString());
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

    private void registraEAccedi(String email) throws Exception {
        userService.register(new User("Anna", "Bianchi", email, passwordEncoder.encode(PASSWORD)),
                new PassengerRole());
        HttpResponse<String> paginaDiAccesso = apri("/login");
        HttpResponse<String> risposta = invia("/login",
                Map.of("email", email, "password", PASSWORD, "_csrf", tokenCsrfDi(paginaDiAccesso)));
        assertEquals(302, risposta.statusCode());
    }

    // la lingua di partenza e la scelta

    @Test
    void senzaUnaSceltaLaPaginaEInItalianoAncheSeIlBrowserChiedeInglese() throws Exception {
        HttpResponse<String> risposta = apri("/", "en");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("<html lang=\"it\">"));
        assertTrue(risposta.body().contains("Benvenuto in Viavai"));
        assertFalse(risposta.body().contains("Welcome"));
    }

    @Test
    void conLangEnLaPaginaInizialeEInInglese() throws Exception {
        HttpResponse<String> risposta = apri("/?lang=en");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("<html lang=\"en\">"));
        assertTrue(risposta.body().contains("Welcome to Viavai"));
        assertTrue(risposta.body().contains("Register</a>"));
        assertTrue(risposta.body().contains("sign in</a>"));
        assertFalse(risposta.body().contains("Benvenuto"));
    }

    @Test
    void laLinguaSceltaSiRicordaInUnCookieEResteNelleAltrePagine() throws Exception {
        HttpResponse<String> scelta = apri("/?lang=en");

        List<String> cookie = scelta.headers().allValues("Set-Cookie");
        assertTrue(cookie.stream().anyMatch(c -> c.startsWith("lang=en")),
                "il cookie della lingua non c'è: " + cookie);
        HttpResponse<String> altraPagina = apri("/login");
        assertTrue(altraPagina.body().contains("<html lang=\"en\">"));
        assertTrue(altraPagina.body().contains("Sign in to Viavai"));
        HttpResponse<String> registrazione = apri("/registrazione");
        assertTrue(registrazione.body().contains("Register for Viavai"));
    }

    @Test
    void conLangItSiTornaAllItaliano() throws Exception {
        apri("/?lang=en");

        HttpResponse<String> risposta = apri("/?lang=it");

        assertTrue(risposta.body().contains("<html lang=\"it\">"));
        assertTrue(risposta.body().contains("Benvenuto in Viavai"));
        assertTrue(apri("/login").body().contains("Accedi a Viavai"));
    }

    @Test
    void unaLinguaCheNonCEUsaLItaliano() throws Exception {
        HttpResponse<String> risposta = apri("/?lang=fr");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("<html lang=\"it\">"));
        assertTrue(risposta.body().contains("Benvenuto in Viavai"));
    }

    @Test
    void unaLinguaSenzaSensoNonRompeLaPagina() throws Exception {
        HttpResponse<String> risposta = apri("/?lang=%21%21%21");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("Benvenuto in Viavai"));
    }

    // il collegamento per cambiare lingua (GUI.1: da qualsiasi pagina)

    @Test
    void ogniPaginaHaIlCollegamentoPerCambiareLingua() throws Exception {
        for (String pagina : List.of("/", "/login", "/registrazione")) {
            for (String lingua : List.of("it", "en")) {
                HttpResponse<String> risposta = apri(pagina + "?lang=" + lingua);

                assertEquals(200, risposta.statusCode(), pagina);
                assertTrue(risposta.body().contains("<a href=\"?lang=it\">Italiano</a>"), pagina + " in " + lingua);
                assertTrue(risposta.body().contains("<a href=\"?lang=en\">English</a>"), pagina + " in " + lingua);
            }
        }
    }

    @Test
    void ilTestDelCollegamentoSiAdattaAllaLingua() throws Exception {
        assertTrue(apri("/?lang=it").body().contains("Lingua:"));
        assertTrue(apri("/?lang=en").body().contains("Language:"));
    }

    // la pagina di accesso in inglese

    @Test
    void laPaginaDiAccessoEInInglese() throws Exception {
        HttpResponse<String> risposta = apri("/login?lang=en");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("<title>Sign in - Viavai</title>"));
        assertTrue(risposta.body().contains("Sign in to Viavai"));
        assertTrue(risposta.body().contains("Don't have an account?"));
        assertFalse(risposta.body().contains("Accedi"));
        assertTrue(risposta.body().contains("name=\"email\""));
        assertTrue(risposta.body().contains("name=\"password\""));
    }

    @Test
    void iMessaggiDellaPaginaDiAccessoSonoInInglese() throws Exception {
        apri("/?lang=en");

        assertTrue(apri("/login?error").body().contains("Incorrect email or password."));
        assertTrue(apri("/login?logout").body().contains("You have been signed out."));
        assertTrue(apri("/login?registered").body().contains("Registration complete: you can now sign in."));
    }

    // la pagina di registrazione e i suoi errori in inglese

    @Test
    void laPaginaDiRegistrazioneEInInglese() throws Exception {
        HttpResponse<String> risposta = apri("/registrazione?lang=en");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("<title>Register - Viavai</title>"));
        assertTrue(risposta.body().contains("Register for Viavai"));
        assertTrue(risposta.body().contains("First name"));
        assertTrue(risposta.body().contains("Last name"));
        assertTrue(risposta.body().contains("Driver"));
        assertTrue(risposta.body().contains("Passenger"));
        assertTrue(risposta.body().contains("Already have an account?"));
        assertFalse(risposta.body().contains("Cognome"));
    }

    @Test
    void gliErroriDellaRegistrazioneSonoNellaLinguaScelta() throws Exception {
        HttpResponse<String> form = apri("/registrazione?lang=en");

        HttpResponse<String> risposta = invia("/registrazione", Map.of(
                "firstName", "", "lastName", "", "email", "anna", "password", "123", "role", "",
                "_csrf", tokenCsrfDi(form)));

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("Enter your first name."));
        assertTrue(risposta.body().contains("Enter your last name."));
        assertTrue(risposta.body().contains("Enter a valid email, for example name@example.com."));
        assertTrue(risposta.body().contains("The password must be from 8 to 72 characters long."));
        assertTrue(risposta.body().contains("Choose a role: driver or passenger."));
        assertFalse(risposta.body().contains("Scrivi"));
    }

    @Test
    void gliErroriDellaRegistrazioneRestanoInItalianoSenzaSceltaDellaLingua() throws Exception {
        HttpResponse<String> form = apri("/registrazione", "en");

        HttpResponse<String> risposta = invia("/registrazione", Map.of(
                "firstName", "", "lastName", "Bianchi", "email", "anna@example.com", "password", PASSWORD,
                "role", "driver", "_csrf", tokenCsrfDi(form)));

        assertTrue(risposta.body().contains("Scrivi il nome."));
        assertFalse(risposta.body().contains("Enter your first name."));
    }

    @Test
    void conUnaEmailGiaUsataIlMessaggioEInInglese() throws Exception {
        userService.register(new User("Anna", "Bianchi", "lingua-doppia@example.com",
                passwordEncoder.encode(PASSWORD)), new PassengerRole());
        HttpResponse<String> form = apri("/registrazione?lang=en");

        HttpResponse<String> risposta = invia("/registrazione", Map.of(
                "firstName", "Luca", "lastName", "Rossi", "email", "lingua-doppia@example.com",
                "password", PASSWORD, "role", "driver", "_csrf", tokenCsrfDi(form)));

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("This email is already used by another user."));
    }

    // chi ha fatto l'accesso

    @Test
    void chiHaFattoLAccessoVedeLaPaginaInizialeInInglese() throws Exception {
        registraEAccedi("lingua-accesso@example.com");

        HttpResponse<String> risposta = apri("/?lang=en");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("You are signed in as lingua-accesso@example.com."));
        assertTrue(risposta.body().contains("Sign out"));
        assertFalse(risposta.body().contains("Hai fatto l'accesso"));
    }
}