package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Prova {@link VehicleController}, la pagina «I miei veicoli» (FUN.4, GUI.6, GUI.13 e NFR.4). Ogni prova usa
 * un'email diversa, perché i dati restano finché l'applicazione di test è accesa.
 */
@SpringBootTest
@AutoConfigureMockMvc
class VehicleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    private DriverRole nuovoConducente(String email) {
        DriverRole driver = new DriverRole();
        userService.register(new User("Anna", "Bianchi", email, "cifrata"), driver);
        return driver;
    }

    private MockHttpServletRequestBuilder invia(String email, String modello, String targa, String posti) {
        return post("/veicoli").with(user(email).roles("DRIVER")).with(csrf())
                .param("model", modello)
                .param("plate", targa)
                .param("seats", posti);
    }

    @Test
    void unConducenteNuovoVedeUnElencoVuoto() throws Exception {
        nuovoConducente("vuoto.veicoli@example.com");

        mockMvc.perform(get("/veicoli").with(user("vuoto.veicoli@example.com").roles("DRIVER")))
                .andExpect(status().isOk())
                .andExpect(view().name("veicoli"))
                .andExpect(model().attribute("vehicles", List.of()));
    }

    @Test
    void unVeicoloConDatiGiustiVieneAggiunto() throws Exception {
        DriverRole driver = nuovoConducente("aggiunge.veicoli@example.com");

        mockMvc.perform(invia("aggiunge.veicoli@example.com", "  Fiat Panda ", "ab 123 cd", " 5 "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/veicoli?added"));

        assertEquals(1, driver.getVehicles().size());
        Vehicle vehicle = driver.getVehicles().get(0);
        assertEquals("Fiat Panda", vehicle.getModel());
        assertEquals("AB123CD", vehicle.getPlate());
        assertEquals(5, vehicle.getSeats());
    }

    @Test
    void conDatiSbagliatiLaPaginaSpiegaITreErroriENonAggiungeNiente() throws Exception {
        DriverRole driver = nuovoConducente("sbaglia.veicoli@example.com");

        mockMvc.perform(invia("sbaglia.veicoli@example.com", "   ", "ABCDEFGHIJK", "cinque"))
                .andExpect(status().isOk())
                .andExpect(view().name("veicoli"))
                .andExpect(model().attribute("errors", List.of(
                        "Scrivi il modello, al massimo 50 caratteri.",
                        "Scrivi la targa, al massimo 10 caratteri.",
                        "I posti sono un numero da 2 a 9, compreso il conducente.")));

        assertTrue(driver.getVehicles().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"1, false", "2, true", "9, true", "10, false"})
    void iPostiVannoDaDueANove(String posti, boolean accettato) throws Exception {
        String email = "posti" + posti + ".veicoli@example.com";
        DriverRole driver = nuovoConducente(email);

        mockMvc.perform(invia(email, "Fiat Panda", "AB123CD", posti));

        assertEquals(accettato ? 1 : 0, driver.getVehicles().size());
    }

    @Test
    void unModelloTroppoLungoNonEAccettato() throws Exception {
        DriverRole driver = nuovoConducente("lungo.veicoli@example.com");

        mockMvc.perform(invia("lungo.veicoli@example.com", "a".repeat(51), "AB123CD", "5"))
                .andExpect(view().name("veicoli"));
        mockMvc.perform(invia("lungo.veicoli@example.com", "a".repeat(50), "AB123CD", "5"))
                .andExpect(redirectedUrl("/veicoli?added"));

        assertEquals(1, driver.getVehicles().size());
    }

    @Test
    void gliErroriSonoInIngleseSeSiSceglieLInglese() throws Exception {
        nuovoConducente("english.veicoli@example.com");

        mockMvc.perform(invia("english.veicoli@example.com", "Fiat Panda", "", "5").param("lang", "en"))
                .andExpect(model().attribute("errors",
                        List.of("Enter the licence plate, at most 10 characters.")));
    }

    @Test
    void ognunoVedeSoloISuoiVeicoli() throws Exception {
        DriverRole primo = nuovoConducente("primo.veicoli@example.com");
        nuovoConducente("secondo.veicoli@example.com");
        userService.addVehicle(primo, new Vehicle("Fiat Panda", "AB123CD", 5));

        mockMvc.perform(get("/veicoli").with(user("secondo.veicoli@example.com").roles("DRIVER")))
                .andExpect(model().attribute("vehicles", List.of()));
    }

    @Test
    void unPasseggeroNonPuoUsareLaPagina() throws Exception {
        userService.register(new User("Luca", "Verdi", "passeggero.veicoli@example.com", "cifrata"),
                new PassengerRole());

        mockMvc.perform(get("/veicoli").with(user("passeggero.veicoli@example.com").roles("PASSENGER")))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/veicoli").with(user("passeggero.veicoli@example.com").roles("PASSENGER"))
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void chiNonHaFattoLAccessoVaAllaPaginaDiAccesso() throws Exception {
        mockMvc.perform(get("/veicoli"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("http://localhost/login"));
    }
}