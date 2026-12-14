package it.unibg.viavai.ride;

import java.math.BigDecimal;

/**
 * La regola con cui si calcola il prezzo massimo di un passaggio (requisito FUN.6).
 * Si può cambiare la regola senza toccare il resto del codice (design pattern Strategy).
 */
public interface PricingStrategy {

    /**
     * Calcola il prezzo massimo che il conducente può chiedere a ogni persona.
     *
     * @param km la distanza tra le due zone, in chilometri
     * @param peopleInCar le persone in auto, conducente compreso
     * @return il prezzo massimo per persona, in euro
     */
    BigDecimal maxPrice(BigDecimal km, int peopleInCar);
}