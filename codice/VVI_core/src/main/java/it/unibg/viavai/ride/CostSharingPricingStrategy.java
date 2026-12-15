package it.unibg.viavai.ride;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Il prezzo massimo per la condivisione delle spese (requisito FUN.6): chilometri per il costo di un
 * chilometro, divisi per le persone in auto e arrotondati per difetto al centesimo.
 * Per esempio 14 km con 4 persone in auto: 14 × 0,20 ÷ 4 = 0,70 €.
 */
public class CostSharingPricingStrategy implements PricingStrategy {

    /** Il costo di un chilometro, in euro: 0,20. */
    public static final BigDecimal DEFAULT_RATE_PER_KM = new BigDecimal("0.20");

    /** Il costo di un chilometro, in euro. */
    private final BigDecimal ratePerKm;

    /**
     * Crea la regola con il costo di 0,20 € al chilometro.
     */
    public CostSharingPricingStrategy() {
        this(DEFAULT_RATE_PER_KM);
    }

    /**
     * Crea la regola con un costo al chilometro a scelta.
     *
     * @param ratePerKm il costo di un chilometro, in euro
     * @throws IllegalArgumentException se il costo manca o è negativo
     */
    public CostSharingPricingStrategy(BigDecimal ratePerKm) {
        if (ratePerKm == null || ratePerKm.signum() < 0) {
            throw new IllegalArgumentException("Il costo al chilometro non può mancare né essere negativo");
        }
        this.ratePerKm = ratePerKm;
    }

    /**
     * Calcola il prezzo massimo per persona, arrotondato per difetto al centesimo.
     *
     * @param km la distanza tra le due zone, in chilometri
     * @param peopleInCar le persone in auto, conducente compreso (almeno 1)
     * @return il prezzo massimo per persona, in euro, con due decimali
     * @throws IllegalArgumentException se i chilometri mancano o sono negativi, o se le persone sono meno di 1
     */
    @Override
    public BigDecimal maxPrice(BigDecimal km, int peopleInCar) {
        if (km == null || km.signum() < 0) {
            throw new IllegalArgumentException("I chilometri non possono mancare né essere negativi");
        }
        if (peopleInCar < 1) {
            throw new IllegalArgumentException("In auto c'è almeno una persona");
        }
        return km.multiply(ratePerKm).divide(BigDecimal.valueOf(peopleInCar), 2, RoundingMode.DOWN);
    }
}