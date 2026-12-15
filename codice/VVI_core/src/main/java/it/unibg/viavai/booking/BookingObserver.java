package it.unibg.viavai.booking;

/**
 * Chi vuole sapere quando cambia lo stato di una prenotazione (design pattern Observer, requisito FUN.13).
 * Si registra con {@link BookingService#addObserver(BookingObserver)}.
 */
public interface BookingObserver {

    /**
     * Viene chiamato dopo ogni cambio di stato di una prenotazione, anche quando la prenotazione nasce.
     *
     * @param booking la prenotazione, già nel nuovo stato
     * @param previous lo stato di prima, oppure null se la prenotazione è appena stata creata
     */
    void onStatusChanged(Booking booking, BookingStatus previous);
}