package it.unibg.viavai.ride;

/**
 * Lo stato di un passaggio.
 */
public enum RideStatus {

    /** Il passaggio è pubblicato e si può prenotare. */
    ACTIVE,

    /** Il conducente ha annullato il passaggio (requisito FUN.14). */
    CANCELLED
}