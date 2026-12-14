package it.unibg.viavai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ZoneTest {

    @Test
    void laZonaRicordaIlSuoNome() {
        Zone zone = new Zone("Seriate");

        assertEquals("Seriate", zone.getName());
        assertEquals("Seriate", zone.toString());
        assertNull(zone.getId());
    }

    @Test
    void ilNomeSiPulisceDagliSpaziAllInizioEAllaFine() {
        assertEquals("Dalmine", new Zone("  Dalmine ").getName());
    }

    @Test
    void unNomeVuotoONulloNonVaBene() {
        assertThrows(IllegalArgumentException.class, () -> new Zone(null));
        assertThrows(IllegalArgumentException.class, () -> new Zone(""));
        assertThrows(IllegalArgumentException.class, () -> new Zone("   "));
    }

    @Test
    void dueZoneConLoStessoNomeSonoLaStessaZona() {
        Zone prima = new Zone("Seriate");
        Zone seconda = new Zone("Seriate");

        assertEquals(prima, seconda);
        assertEquals(prima.hashCode(), seconda.hashCode());
        assertNotEquals(prima, new Zone("Dalmine"));
        assertNotEquals(prima, null);
    }
}