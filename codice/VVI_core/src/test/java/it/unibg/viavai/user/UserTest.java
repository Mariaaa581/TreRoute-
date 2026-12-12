package it.unibg.viavai.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserTest {

    private User nuovoUtente() {
        return new User("Anna", "Bianchi", "anna@example.com", "segreta");
    }

    @Test
    void creaUnUtenteConNomeCognomeEmailEPassword() {
        User user = nuovoUtente();

        assertEquals("Anna", user.getFirstName());
        assertEquals("Bianchi", user.getLastName());
        assertEquals("anna@example.com", user.getEmail());
        assertEquals("segreta", user.getPassword());
        assertNull(user.getId());
        assertNull(user.getRole());
    }

    @Test
    void unUtenteConRuoloDiConducenteEUnConducente() {
        User user = nuovoUtente();

        user.setRole(new DriverRole());

        assertTrue(user.isDriver());
        assertFalse(user.isPassenger());
    }

    @Test
    void unUtenteConRuoloDiPasseggeroEUnPasseggero() {
        User user = nuovoUtente();

        user.setRole(new PassengerRole());

        assertTrue(user.isPassenger());
        assertFalse(user.isDriver());
    }

    @Test
    void unUtenteSenzaRuoloNonEConducenteNePasseggero() {
        User user = nuovoUtente();

        assertFalse(user.isDriver());
        assertFalse(user.isPassenger());
    }

    @Test
    void cambiandoRuoloRestaUnSoloRuolo() {
        User user = nuovoUtente();
        user.setRole(new DriverRole());

        user.setRole(new PassengerRole());

        assertTrue(user.isPassenger());
        assertFalse(user.isDriver());
    }
}