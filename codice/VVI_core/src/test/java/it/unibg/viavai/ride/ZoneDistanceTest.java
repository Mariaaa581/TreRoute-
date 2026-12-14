package it.unibg.viavai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ZoneDistanceTest {

    private final Zone seriate = new Zone("Seriate");
    private final Zone dalmine = new Zone("Dalmine");

    @Test
    void laDistanzaRicordaLeDueZoneEIChilometri() {
        ZoneDistance distance = new ZoneDistance(seriate, dalmine, new BigDecimal("14.0"));

        assertSame(seriate, distance.getFromZone());
        assertSame(dalmine, distance.getToZone());
        assertEquals(new BigDecimal("14.0"), distance.getKm());
    }

    @Test
    void senzaUnaDelleDueZoneLanciaUnErrore() {
        BigDecimal km = new BigDecimal("14.0");

        assertThrows(IllegalArgumentException.class, () -> new ZoneDistance(null, dalmine, km));
        assertThrows(IllegalArgumentException.class, () -> new ZoneDistance(seriate, null, km));
    }

    @Test
    void iChilometriNonPossonoMancareNeEssereNegativi() {
        assertThrows(IllegalArgumentException.class, () -> new ZoneDistance(seriate, dalmine, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ZoneDistance(seriate, dalmine, new BigDecimal("-0.1")));
    }

    @Test
    void zeroChilometriVanno() {
        assertEquals(0, new ZoneDistance(seriate, dalmine, BigDecimal.ZERO).getKm().signum());
    }
}