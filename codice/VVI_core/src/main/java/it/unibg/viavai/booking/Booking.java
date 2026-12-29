package it.unibg.viavai.booking;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.user.PassengerRole;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * La prenotazione di un posto su un passaggio, chiesta da un passeggero per alcuni giorni della settimana
 * (requisito FUN.10). Nasce nello stato {@link BookingStatus#REQUESTED} e cambia stato con {@link #confirm()},
 * {@link #reject()}, {@link #cancel()} e {@link #expire()}. I posti liberi del passaggio li gestisce la prenotazione
 * stessa: li toglie quando è confermata e li restituisce quando una prenotazione confermata viene annullata.
 * Si crea con {@link BookingService}, che controlla i dati. Per cambiare stato e avvisare gli osservatori
 * si usano i metodi di {@link BookingService}: chiamare direttamente quelli di questa classe cambia lo stato
 * ma non avvisa nessuno.
 */
public class Booking {

    /** Identificativo della prenotazione, assegnato quando verrà salvata nel database. */
    private Long id;

    /** Il passaggio prenotato. */
    private final Ride ride;

    /** Il passeggero che ha chiesto il posto. */
    private final PassengerRole passenger;

    /** I giorni della settimana per cui vale la prenotazione. */
    private final Set<DayOfWeek> days;

    /** Il momento in cui il passeggero ha chiesto il posto: da qui si contano le 48 ore della scadenza (FUN.15). */
    private final LocalDateTime requestedAt;

    /** Lo stato della prenotazione. */
    private BookingStatus status = BookingStatus.REQUESTED;

    /**
     * Crea una prenotazione nello stato {@link BookingStatus#REQUESTED}. La usa solo {@link BookingService},
     * dopo aver controllato i dati.
     *
     * @param ride il passaggio prenotato
     * @param passenger il passeggero
     * @param days i giorni della settimana prenotati
     * @param requestedAt il momento della richiesta
     */
    Booking(Ride ride, PassengerRole passenger, Set<DayOfWeek> days, LocalDateTime requestedAt) {
        this.ride = ride;
        this.passenger = passenger;
        EnumSet<DayOfWeek> copy = EnumSet.noneOf(DayOfWeek.class);
        copy.addAll(days);
        this.days = Collections.unmodifiableSet(copy);
        this.requestedAt = requestedAt;
    }

    /**
     * Conferma la prenotazione, cioè il conducente accetta la richiesta: prende un posto del passaggio
     * e lo stato diventa {@link BookingStatus#CONFIRMED} (requisito FUN.11). Se non si può prendere
     * il posto, la prenotazione resta nello stato {@link BookingStatus#REQUESTED}.
     *
     * @throws IllegalStateException se la prenotazione non è nello stato richiesta,
     *     oppure se il passaggio è annullato o non ha più posti liberi
     */
    public void confirm() {
        if (status != BookingStatus.REQUESTED) {
            throw new IllegalStateException("Si può confermare solo una prenotazione richiesta");
        }
        ride.takeSeat();
        status = BookingStatus.CONFIRMED;
    }

    /**
     * Rifiuta la richiesta: lo stato diventa {@link BookingStatus#REJECTED} (requisito FUN.11).
     *
     * @throws IllegalStateException se la prenotazione non è nello stato richiesta
     */
    public void reject() {
        if (status != BookingStatus.REQUESTED) {
            throw new IllegalStateException("Si può rifiutare solo una prenotazione richiesta");
        }
        status = BookingStatus.REJECTED;
    }

    /**
     * Annulla la prenotazione: lo stato diventa {@link BookingStatus#CANCELLED}. Se era confermata,
     * il posto torna libero (requisiti FUN.12 e FUN.14).
     *
     * @throws IllegalStateException se la prenotazione non è nello stato richiesta o confermata
     */
    public void cancel() {
        if (status == BookingStatus.CONFIRMED) {
            ride.releaseSeat();
        } else if (status != BookingStatus.REQUESTED) {
            throw new IllegalStateException("Si può annullare solo una prenotazione richiesta o confermata");
        }
        status = BookingStatus.CANCELLED;
    }

    /**
     * Fa scadere la richiesta, perché il conducente non ha risposto: lo stato diventa
     * {@link BookingStatus#EXPIRED} (requisito FUN.15).
     *
     * @throws IllegalStateException se la prenotazione non è nello stato richiesta
     */
    public void expire() {
        if (status != BookingStatus.REQUESTED) {
            throw new IllegalStateException("Può scadere solo una prenotazione richiesta");
        }
        status = BookingStatus.EXPIRED;
    }
    
    /**
     * Dà alla prenotazione il suo identificativo. Lo fa {@link BookingService} quando la registra.
     *
     * @param id l'identificativo
     */
    void setId(Long id) {
        this.id = id;
    }
    /**
     * Restituisce l'identificativo della prenotazione.
     *
     * @return l'identificativo, oppure null se la prenotazione non è ancora stata salvata
     */
    public Long getId() {
        return id;
    }

    /**
     * Restituisce il passaggio prenotato.
     *
     * @return il passaggio
     */
    public Ride getRide() {
        return ride;
    }

    /**
     * Restituisce il passeggero.
     *
     * @return il ruolo del passeggero che ha chiesto il posto
     */
    public PassengerRole getPassenger() {
        return passenger;
    }

    /**
     * Restituisce i giorni prenotati.
     *
     * @return i giorni della settimana, non modificabili dall'esterno
     */
    public Set<DayOfWeek> getDays() {
        return days;
    }

    /**
     * Restituisce il momento della richiesta.
     *
     * @return quando il passeggero ha chiesto il posto
     */
    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    /**
     * Restituisce lo stato della prenotazione.
     *
     * @return lo stato
     */
    public BookingStatus getStatus() {
        return status;
    }
}