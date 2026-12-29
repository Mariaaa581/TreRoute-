package it.unibg.viavai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ZoneDistanceTableTest {

    private final Zone bergamo = new Zone("Bergamo");
    private final Zone seriate = new Zone("Seriate");
    private final Zone dalmine = new Zone("Dalmine");

    private ZoneDistanceTable table;

    @BeforeEach
    void caricaDueDistanze() {
        table = ZoneDistanceTable.getInstance();
        table.load(List.of(
                new ZoneDistance(seriate, dalmine, new BigDecimal("14.0")),
                new ZoneDistance(bergamo, seriate, new BigDecimal("7.0"))));
    }

    @AfterEach
    void svuotaLaTabella() {
        table.load(List.of());
    }

    @Test
    void trovaLaDistanzaTraDueZone() {
        assertEquals(new BigDecimal("14.0"), table.getKm(seriate, dalmine));
    }

    @Test
    void laDistanzaValeNeiDueSensi() {
        assertEquals(new BigDecimal("14.0"), table.getKm(dalmine, seriate));
        assertEquals(new BigDecimal("7.0"), table.getKm(seriate, bergamo));
    }

    @Test
    void traUnaZonaESeStessaLaDistanzaEZero() {
        assertEquals(0, table.getKm(seriate, seriate).signum());
    }

    @Test
    void unaCoppiaCheNonEInTabellaLanciaUnErrore() {
        assertThrows(IllegalArgumentException.class, () -> table.getKm(bergamo, dalmine));
    }

    @Test
    void senzaUnaZonaLanciaUnErrore() {
        assertThrows(IllegalArgumentException.class, () -> table.getKm(null, dalmine));
        assertThrows(IllegalArgumentException.class, () -> table.getKm(seriate, null));
    }

    @Test
    void caricareDiNuovoSostituisceLeDistanzeDiPrima() {
        table.load(List.of(new ZoneDistance(bergamo, dalmine, new BigDecimal("10.5"))));

        assertEquals(new BigDecimal("10.5"), table.getKm(bergamo, dalmine));
        assertThrows(IllegalArgumentException.class, () -> table.getKm(seriate, dalmine));
    }

    @Test
    void lElencoDaCaricareNonPuoEssereNulloNeAvereValoriNulli() {
        assertThrows(IllegalArgumentException.class, () -> table.load(null));
        assertThrows(IllegalArgumentException.class, () -> table.load(Arrays.asList((ZoneDistance) null)));
    }

    @Test
    void laTabellaEUnicaPerTuttaLApplicazione() {
        assertSame(table, ZoneDistanceTable.getInstance());
    }
    
    @Test
    void elencaOgniZonaUnaVoltaInOrdineAlfabetico() {
        assertEquals(List.of(bergamo, dalmine, seriate), table.getZones());
    }
    
}