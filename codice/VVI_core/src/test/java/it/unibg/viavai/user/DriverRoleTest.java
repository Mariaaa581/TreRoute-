package it.unibg.viavai.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DriverRoleTest {

    @Test
    void ilConducentePuoPubblicareUnPassaggio() {
        assertTrue(new DriverRole().canPublishRides());
    }

    @Test
    void ilConducenteNonPuoPrenotareUnPassaggio() {
        assertFalse(new DriverRole().canBookRides());
    }

    @Test
    void ilConducenteAppenaCreatoNonHaVeicoli() {
        assertTrue(new DriverRole().getVehicles().isEmpty());
    }

    @Test
    void ilConducenteAggiungeUnVeicolo() {
        DriverRole driver = new DriverRole();
        Vehicle vehicle = new Vehicle("Fiat Panda", "AB123CD", 5);

        driver.addVehicle(vehicle);

        assertEquals(1, driver.getVehicles().size());
        assertSame(vehicle, driver.getVehicles().get(0));
    }

    @Test
    void ilConducenteNonAccettaUnVeicoloNullo() {
        DriverRole driver = new DriverRole();

        assertThrows(IllegalArgumentException.class, () -> driver.addVehicle(null));
    }
}