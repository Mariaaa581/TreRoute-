package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Prova la registrazione di un nuovo utente e il suo primo accesso (requisiti FUN.1, FUN.2 e NFR.4).
 * Ogni prova usa un'email diversa, perché gli utenti registrati restano in memoria per tutta la durata
 * dei test. Le prove sui dati sbagliati sono in {@link RegistrationValidationTest}.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrationControllerTest {

    private static final String PASSWORD = "segreta123";
    private static final String ERRORE_EMAIL_USATA = "Questa email è già usata da un altro utente.";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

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

    private ResultActions registraAnna(String email, String ruolo) throws Exception {
        return registra("Anna", "Bianchi", email, PASSWORD, ruolo);
    }

    // la pagina (FUN.1)

    @Test
    void laPaginaDiRegistrazioneSiVedeSenzaAccedere() throws Exception {
        mockMvc.perform(get("/registrazione"))
                .andExpect(status().isOk())
                .andExpect(view().name("registrazione"))
                .andExpect(model().attributeExists("form"))
                .andExpect(model().attributeDoesNotExist("errors"));
    }

    // una registrazione giusta (FUN.1 e FUN.2)

    @Test
    void unaRegistrazioneGiustaCreaUnPasseggero() throws Exception {
        registraAnna("passeggero@example.com", "passenger")
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        User user = userService.findByEmail("passeggero@example.com");
        assertNotNull(user);
        assertEquals("Anna", user.getFirstName());
        assertEquals("Bianchi", user.getLastName());
        assertEquals("passeggero@example.com", user.getEmail());
        assertTrue(user.isPassenger());
    }

    @Test
    void unaRegistrazioneGiustaCreaUnConducente() throws Exception {
        registraAnna("conducente@example.com", "driver")
                .andExpect(redirectedUrl("/login?registered"));

        User user = userService.findByEmail("conducente@example.com");
        assertNotNull(user);
        assertTrue(user.isDriver());
    }

    @Test
    void laPasswordSiSalvaCifrata() throws Exception {
        registraAnna("cifrata@example.com", "driver");

        String salvata = userService.findByEmail("cifrata@example.com").getPassword();
        assertNotEquals(PASSWORD, salvata);
        assertTrue(passwordEncoder.matches(PASSWORD, salvata));
    }

    @Test
    void gliSpaziAgliEstremiDiNomeCognomeEEmailSiTolgono() throws Exception {
        registra("  Anna ", " Bianchi  ", "  spazi@example.com ", PASSWORD, "passenger")
                .andExpect(redirectedUrl("/login?registered"));

        User user = userService.findByEmail("spazi@example.com");
        assertEquals("Anna", user.getFirstName());
        assertEquals("Bianchi", user.getLastName());
        assertEquals("spazi@example.com", user.getEmail());
    }

    // l'email deve essere nuova (FUN.1)

    @Test
    void unEmailGiaUsataSiRifiutaAncheConLeMaiuscole() throws Exception {
        registraAnna("doppia@example.com", "passenger").andExpect(redirectedUrl("/login?registered"));

        registra("Luca", "Rossi", "DOPPIA@Example.com", PASSWORD, "driver")
                .andExpect(status().isOk())
                .andExpect(view().name("registrazione"))
                .andExpect(model().attribute("errors", List.of(ERRORE_EMAIL_USATA)));

        User user = userService.findByEmail("doppia@example.com");
        assertEquals("Anna", user.getFirstName());
        assertTrue(user.isPassenger());
    }

    // la sicurezza (NFR.4)

    @Test
    void senzaIlTokenCsrfLaRegistrazioneNonSiFa() throws Exception {
        mockMvc.perform(post("/registrazione")
                        .param("firstName", "Anna")
                        .param("lastName", "Bianchi")
                        .param("email", "csrf@example.com")
                        .param("password", PASSWORD)
                        .param("role", "driver"))
                .andExpect(status().isForbidden());

        assertNull(userService.findByEmail("csrf@example.com"));
    }

    @Test
    void dopoLaRegistrazioneSiPuoAccedere() throws Exception {
        registraAnna("accedi@example.com", "passenger").andExpect(redirectedUrl("/login?registered"));

        mockMvc.perform(formLogin("/login").user("email", "accedi@example.com").password("password", PASSWORD))
                .andExpect(authenticated().withUsername("accedi@example.com"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void ilConducenteRegistratoAccedeConIlPermessoDiConducente() throws Exception {
        registraAnna("permessoconducente@example.com", "driver");

        mockMvc.perform(formLogin("/login").user("email", "permessoconducente@example.com")
                        .password("password", PASSWORD))
                .andExpect(authenticated().withRoles("DRIVER"));
    }

    @Test
    void ilPasseggeroRegistratoAccedeConIlPermessoDiPasseggero() throws Exception {
        registraAnna("permessopasseggero@example.com", "passenger");

        mockMvc.perform(formLogin("/login").user("email", "permessopasseggero@example.com")
                        .password("password", PASSWORD))
                .andExpect(authenticated().withRoles("PASSENGER"));
    }
}