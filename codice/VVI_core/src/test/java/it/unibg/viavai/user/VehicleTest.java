package it.unibg.viavai.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class VehicleTest {

    @Test
    void creaUnVeicoloConModelloTargaEPosti() {
        Vehicle vehicle = new Vehicle("Fiat Panda", "AB123CD", 5);

        assertEquals("Fiat Panda", vehicle.getModel());
        assertEquals("AB123CD", vehicle.getPlate());
        assertEquals(5, vehicle.getSeats());
        assertNull(vehicle.getId());
    }

    @Test
    void accettaUnVeicoloConDuePosti() {
        Vehicle vehicle = new Vehicle("Smart", "EF456GH", 2);

        assertEquals(2, vehicle.getSeats());
    }

    @Test
    void rifiutaUnVeicoloConUnSoloPosto() {
        assertThrows(IllegalArgumentException.class, () -> new Vehicle("Smart", "EF456GH", 1));
    }
}