package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Prova le pagine JSP con un server vero (Tomcat acceso su una porta a caso). MockMvc le pagine JSP non le
 * apre davvero, quindi qui si controlla che la sicurezza lasci vedere la pagina iniziale e quella di accesso.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PagineJspTest {

    @LocalServerPort
    private int porta;

    private HttpResponse<String> chiedi(String indirizzo) throws Exception {
        HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();
        HttpRequest richiesta = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + indirizzo))
                .GET()
                .build();
        return client.send(richiesta, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void laPaginaDiAccessoSiVedeConLaForm() throws Exception {
        HttpResponse<String> risposta = chiedi("/login");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("name=\"email\""));
        assertTrue(risposta.body().contains("name=\"password\""));
        assertTrue(risposta.body().contains("name=\"_csrf\""));
    }

    @Test
    void laPaginaInizialeSiVedeSenzaAccedere() throws Exception {
        HttpResponse<String> risposta = chiedi("/");

        assertEquals(200, risposta.statusCode());
        assertTrue(risposta.body().contains("Benvenuto in Viavai"));
    }
}