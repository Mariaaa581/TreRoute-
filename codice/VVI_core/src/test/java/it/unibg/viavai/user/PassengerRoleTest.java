package it.unibg.viavai.user;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PassengerRoleTest {

    @Test
    void ilPasseggeroPuoPrenotareUnPassaggio() {
        assertTrue(new PassengerRole().canBookRides());
    }

    @Test
    void ilPasseggeroNonPuoPubblicareUnPassaggio() {
        assertFalse(new PassengerRole().canPublishRides());
    }
}