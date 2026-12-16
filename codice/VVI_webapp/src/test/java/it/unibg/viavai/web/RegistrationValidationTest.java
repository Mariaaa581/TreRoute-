package it.unibg.viavai.web;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import it.unibg.viavai.user.UserService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Prova i controlli sui dati della registrazione (requisiti FUN.1 e FUN.2): se un dato manca o non va
 * bene, l'utente non viene registrato e la pagina mostra il messaggio di errore. Ogni prova usa un'email
 * diversa, perché gli utenti registrati restano in memoria per tutta la durata dei test.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrationValidationTest {

    private static final String PASSWORD = "segreta123";

    private static final String ERRORE_NOME = "Scrivi il nome.";
    private static final String ERRORE_COGNOME = "Scrivi il cognome.";
    private static final String ERRORE_EMAIL = "Scrivi un'email valida, per esempio nome@example.com.";
    private static final String ERRORE_PASSWORD = "La password deve avere da 8 a 72 caratteri.";
    private static final String ERRORE_RUOLO = "Scegli il ruolo: conducente o passeggero.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    private ResultActions registra(String nome, String cognome, String email, String password, String ruolo)
            throws Exception {
        return mockMvc.perform(post("/registrazione")
                .with(csrf())
                .param("firstName", nome)
                .param("lastName", cognome)
                .param("email", email)
                .param("password", password)
                .param("role", ruolo));
    }

    private void controllaChiNonSiRegistra(ResultActions risposta, String email, String... errori)
            throws Exception {
        risposta.andExpect(status().isOk())
                .andExpect(view().name("registrazione"))
                .andExpect(model().attribute("errors", List.of(errori)));
        assertNull(userService.findByEmail(email));
    }

    @Test
    void senzaNomeNonSiRegistra() throws Exception {
        controllaChiNonSiRegistra(
                registra("", "Bianchi", "senzanome@example.com", PASSWORD, "driver"),
                "senzanome@example.com", ERRORE_NOME);
    }

    @Test
    void unCognomeDiSoliSpaziNonSiRegistra() throws Exception {
        controllaChiNonSiRegistra(
                registra("Anna", "   ", "senzacognome@example.com", PASSWORD, "driver"),
                "senzacognome@example.com", ERRORE_COGNOME);
    }

    @Test
    void unEmailNonValidaNonSiRegistra() throws Exception {
        for (String email : List.of("anna", "anna@", "anna@example", "@example.com", "an na@example.com")) {
            controllaChiNonSiRegistra(registra("Anna", "Bianchi", email, PASSWORD, "driver"), email, ERRORE_EMAIL);
        }
    }

    @Test
    void laPasswordDeveAvereAlmenoOttoCaratteri() throws Exception {
        controllaChiNonSiRegistra(
                registra("Anna", "Bianchi", "corta@example.com", "1234567", "driver"),
                "corta@example.com", ERRORE_PASSWORD);

        registra("Anna", "Bianchi", "ottocaratteri@example.com", "12345678", "driver")
                .andExpect(redirectedUrl("/login?registered"));
    }

    @Test
    void laPasswordNonPuoEssereLungaPiuDi72Byte() throws Exception {
        controllaChiNonSiRegistra(
                registra("Anna", "Bianchi", "lunga@example.com", "a".repeat(73), "driver"),
                "lunga@example.com", ERRORE_PASSWORD);
        // una lettera accentata occupa 2 byte: 37 lettere sono 74 byte, 36 lettere sono 72 byte
        controllaChiNonSiRegistra(
                registra("Anna", "Bianchi", "accentata@example.com", "è".repeat(37), "driver"),
                "accentata@example.com", ERRORE_PASSWORD);

        registra("Anna", "Bianchi", "settantadue@example.com", "a".repeat(72), "driver")
                .andExpect(redirectedUrl("/login?registered"));
        registra("Anna", "Bianchi", "accentata72@example.com", "è".repeat(36), "driver")
                .andExpect(redirectedUrl("/login?registered"));
    }

    @Test
    void senzaRuoloNonSiRegistra() throws Exception {
        controllaChiNonSiRegistra(
                registra("Anna", "Bianchi", "senzaruolo@example.com", PASSWORD, ""),
                "senzaruolo@example.com", ERRORE_RUOLO);
    }

    @Test
    void unRuoloSconosciutoNonSiRegistra() throws Exception {
        controllaChiNonSiRegistra(
                registra("Anna", "Bianchi", "admin@example.com", PASSWORD, "admin"),
                "admin@example.com", ERRORE_RUOLO);
    }

    @Test
    void conTuttiIDatiMancantiLaPaginaMostraTuttiGliErrori() throws Exception {
        mockMvc.perform(post("/registrazione").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("registrazione"))
                .andExpect(model().attribute("errors",
                        List.of(ERRORE_NOME, ERRORE_COGNOME, ERRORE_EMAIL, ERRORE_PASSWORD, ERRORE_RUOLO)));
    }

    @Test
    void conUnErroreTornanoNellaFormITestoScrittoMaNonLaPassword() throws Exception {
        registra("Anna", "Bianchi", "ritorno@example.com", PASSWORD, "")
                .andExpect(model().attribute("form", hasProperty("firstName", is("Anna"))))
                .andExpect(model().attribute("form", hasProperty("lastName", is("Bianchi"))))
                .andExpect(model().attribute("form", hasProperty("email", is("ritorno@example.com"))))
                .andExpect(model().attribute("form", hasProperty("password", is(""))));
    }
}