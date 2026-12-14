package it.unibg.viavai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CostSharingPricingStrategyTest {

    private final CostSharingPricingStrategy strategy = new CostSharingPricingStrategy();

    @Test
    void calcolaIlPrezzoMassimoDelloEsempioDelRequisitoFun6() {
        // da Seriate a Dalmine, 14 km, 3 posti offerti più il conducente: 14 × 0,20 ÷ 4
        assertEquals(new BigDecimal("0.70"), strategy.maxPrice(new BigDecimal("14.0"), 4));
    }

    @Test
    void arrotondaPerDifettoAlCentesimo() {
        // 7 × 0,20 ÷ 3 = 0,4666...: il massimo è 0,46 e non 0,47
        assertEquals(new BigDecimal("0.46"), strategy.maxPrice(new BigDecimal("7.0"), 3));
    }

    @Test
    void conDistanzaZeroIlPrezzoMassimoEZero() {
        assertEquals(new BigDecimal("0.00"), strategy.maxPrice(BigDecimal.ZERO, 4));
    }

    @Test
    void conUnaPersonaSolaNonSiDivide() {
        assertEquals(new BigDecimal("2.00"), strategy.maxPrice(new BigDecimal("10"), 1));
    }

    @Test
    void ilCostoAlChilometroSiPuoCambiare() {
        CostSharingPricingStrategy piuCara = new CostSharingPricingStrategy(new BigDecimal("0.30"));

        assertEquals(new BigDecimal("1.50"), piuCara.maxPrice(new BigDecimal("10"), 2));
    }

    @Test
    void iChilometriNonPossonoMancareNeEssereNegativi() {
        assertThrows(IllegalArgumentException.class, () -> strategy.maxPrice(null, 4));
        assertThrows(IllegalArgumentException.class, () -> strategy.maxPrice(new BigDecimal("-1"), 4));
    }

    @Test
    void inAutoCEAlmenoUnaPersona() {
        assertThrows(IllegalArgumentException.class, () -> strategy.maxPrice(new BigDecimal("14.0"), 0));
        assertThrows(IllegalArgumentException.class, () -> strategy.maxPrice(new BigDecimal("14.0"), -1));
    }

    @Test
    void ilCostoAlChilometroNonPuoMancareNeEssereNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new CostSharingPricingStrategy(null));
        assertThrows(IllegalArgumentException.class,
                () -> new CostSharingPricingStrategy(new BigDecimal("-0.20")));
    }
}