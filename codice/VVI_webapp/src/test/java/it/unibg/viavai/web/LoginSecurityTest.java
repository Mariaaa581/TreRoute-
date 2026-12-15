package it.unibg.viavai.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prova le regole di sicurezza e l'accesso con email e password (requisiti FUN.3 e NFR.4).
 */
@SpringBootTest
@AutoConfigureMockMvc
class LoginSecurityTest {

    private static final String EMAIL = "anna@example.com";
    private static final String PASSWORD = "segreta";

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

    @Test
    void laPaginaDiAccessoSiVedeSenzaAccedere() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void laPaginaInizialeSiVedeSenzaAccedere() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }

    @Test
    void unaPaginaRiservataPortaAllaPaginaDiAccesso() throws Exception {
        mockMvc.perform(get("/prenotazioni"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }

    @Test
    void conEmailEPasswordGiusteSiAccede() throws Exception {
        mockMvc.perform(formLogin("/login").user("email", EMAIL).password("password", PASSWORD))
                .andExpect(authenticated().withUsername(EMAIL))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void lEmailSiPuoScrivereAncheConLeMaiuscole() throws Exception {
        mockMvc.perform(formLogin("/login").user("email", "ANNA@Example.com").password("password", PASSWORD))
                .andExpect(authenticated().withUsername(EMAIL));
    }

    @Test
    void conLaPasswordSbagliataNonSiAccede() throws Exception {
        mockMvc.perform(formLogin("/login").user("email", EMAIL).password("password", "sbagliata"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void conUnEmailNonRegistrataNonSiAccede() throws Exception {
        mockMvc.perform(formLogin("/login").user("email", "nessuno@example.com").password("password", PASSWORD))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }
}