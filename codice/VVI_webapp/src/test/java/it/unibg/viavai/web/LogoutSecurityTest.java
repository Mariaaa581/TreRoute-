package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prova l'uscita dall'account (parte dell'accesso, requisiti FUN.3 e NFR.4): si esce solo inviando con POST
 * la form di /logout, con il token CSRF.
 */
@SpringBootTest
@AutoConfigureMockMvc
class LogoutSecurityTest {

    private static final String EMAIL = "esci@example.com";
    private static final String PASSWORD = "segreta123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void registraUnUtente() {
        if (userService.findByEmail(EMAIL) == null) {
            User user = new User("Anna", "Bianchi", EMAIL, passwordEncoder.encode(PASSWORD));
            userService.register(user, new PassengerRole());
        }
    }

    private MockHttpSession accedi() throws Exception {
        return (MockHttpSession) mockMvc
                .perform(formLogin("/login").user("email", EMAIL).password("password", PASSWORD))
                .andExpect(authenticated().withUsername(EMAIL))
                .andReturn()
                .getRequest()
                .getSession(false);
    }

    @Test
    void conLUscitaSiTornaAllaPaginaDiAccesso() throws Exception {
        MockHttpSession sessione = accedi();

        mockMvc.perform(post("/logout").with(csrf()).session(sessione))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(unauthenticated());

        assertTrue(sessione.isInvalid());
    }

    @Test
    void dopoLUscitaUnaPaginaRiservataPortaAllaPaginaDiAccesso() throws Exception {
        MockHttpSession sessione = accedi();
        mockMvc.perform(post("/logout").with(csrf()).session(sessione));

        mockMvc.perform(get("/prenotazioni").session(sessione))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void senzaIlTokenCsrfNonSiEsce() throws Exception {
        MockHttpSession sessione = accedi();

        mockMvc.perform(post("/logout").session(sessione))
                .andExpect(status().isForbidden())
                .andExpect(authenticated().withUsername(EMAIL));

        assertFalse(sessione.isInvalid());
    }

    @Test
    void chiNonHaFattoLAccessoPuoUscireSenzaErrori() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }
}