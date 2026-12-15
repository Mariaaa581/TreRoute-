package it.unibg.viavai.booking;

	/**
	 * Lo stato di una prenotazione (requisiti FUN.10, FUN.11, FUN.12, FUN.14 e FUN.15).
	 * Si parte sempre da {@link #REQUESTED}. Da {@link #REQUESTED} si passa a {@link #CONFIRMED}, {@link #REJECTED},
	 * {@link #CANCELLED} o {@link #EXPIRED}; da {@link #CONFIRMED} si passa solo a {@link #CANCELLED}.
	 * Gli altri stati sono finali.
	 */
	public enum BookingStatus {

	    /** Richiesta: il passeggero ha chiesto un posto e il conducente non ha ancora risposto. */
	    REQUESTED,

	    /** Confermata: il conducente ha accettato e il posto è stato tolto dai posti liberi. */
	    CONFIRMED,

	    /** Rifiutata: il conducente ha rifiutato la richiesta. */
	    REJECTED,

	    /** Annullata: l'ha annullata il passeggero, oppure il conducente ha annullato il passaggio. */
	    CANCELLED,

	    /** Scaduta: il conducente non ha risposto entro 48 ore. */
	    EXPIRED
}

