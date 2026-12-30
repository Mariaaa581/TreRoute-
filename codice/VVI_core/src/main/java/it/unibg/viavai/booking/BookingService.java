package it.unibg.viavai.booking;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Servizio delle prenotazioni: crea le richieste di posto e le fa accettare, rifiutare, annullare o scadere
 * (requisiti FUN.10, FUN.11, FUN.12, FUN.14 e FUN.15). A ogni cambio di stato avvisa i {@link BookingObserver}
 * registrati (design pattern Observer, requisito FUN.13). Per ora le prenotazioni restano in memoria.
 * Quando arriverà il database, cambierà solo il modo di salvarle.
 *
 * <p>La richiesta non toglie posti liberi: li toglie l'accettazione del conducente. Chi può fare cosa
 * (per esempio che solo il conducente del passaggio possa accettare una richiesta, NFR.4)
 * si controlla nelle pagine web. Se un osservatore lancia un errore, l'errore arriva a chi ha chiamato il servizio,
 * ma la prenotazione ha già cambiato stato.
 */
public class BookingService {

    /** Il registro dei messaggi di log di questo servizio (NFR.8). */
    private static final Logger LOG = LogManager.getLogger(BookingService.class);

    /** Tempo dopo cui una richiesta senza risposta scade (FUN.15). */
    private static final Duration REQUEST_VALIDITY = Duration.ofHours(48);

    /** L'orologio che dà il momento delle richieste e delle scadenze: nei test si può sostituire. */
    private final Clock clock;

    /** Le prenotazioni create, in ordine di creazione, anche quelle non più attive. */
    private final List<Booking> bookings = new CopyOnWriteArrayList<>();

    /** L'ultimo identificativo dato a una prenotazione. */
    private final AtomicLong lastId = new AtomicLong();
    
    /** Chi viene avvisato a ogni cambio di stato. */
    private final CopyOnWriteArrayList<BookingObserver> observers = new CopyOnWriteArrayList<>();

    /**
     * Crea il servizio con l'orologio del sistema.
     */
    public BookingService() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Crea il servizio con un orologio a scelta, per esempio uno fermo nei test.
     *
     * @param clock l'orologio che dà il momento delle richieste e delle scadenze
     * @throws IllegalArgumentException se l'orologio manca
     */
    public BookingService(Clock clock) {
        if (clock == null) {
            throw new IllegalArgumentException("Serve l'orologio");
        }
        this.clock = clock;
    }

    /**
     * Registra un osservatore, che da ora viene avvisato a ogni cambio di stato. Se è già registrato,
     * non succede niente.
     *
     * @param observer l'osservatore da registrare
     * @throws IllegalArgumentException se l'osservatore manca
     */
    public void addObserver(BookingObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("L'osservatore non può essere nullo");
        }
        observers.addIfAbsent(observer);
    }

    /**
     * Il passeggero chiede un posto su un passaggio, scegliendo i giorni della settimana (requisito FUN.10).
     * La prenotazione nasce nello stato {@link BookingStatus#REQUESTED} e non toglie posti liberi:
     * li toglie l'accettazione. Gli osservatori vengono avvisati con lo stato di prima {@code null}.
     *
     * @param ride il passaggio
     * @param passenger il passeggero
     * @param days i giorni della settimana, almeno uno, scelti tra quelli in cui il passaggio parte
     * @return la prenotazione creata
     * @throws IllegalArgumentException se mancano il passaggio, il passeggero o i giorni,
     *     o se un giorno scelto non è tra quelli del passaggio
     * @throws IllegalStateException se il passaggio è annullato, se non ha posti liberi
     *     o se il passeggero ha già una prenotazione richiesta o confermata per lo stesso passaggio
     */
    public Booking requestSeat(Ride ride, PassengerRole passenger, Set<DayOfWeek> days) {
        if (ride == null || passenger == null || days == null || days.isEmpty()) {
            throw new IllegalArgumentException("Servono il passaggio, il passeggero e almeno un giorno");
        }
        if (!ride.getWeekDays().containsAll(days)) {
            throw new IllegalArgumentException("Il passaggio non parte in tutti i giorni scelti");
        }
        if (ride.getStatus() != RideStatus.ACTIVE) {
            LOG.warn("Richiesta rifiutata: il passaggio {} è annullato", route(ride));
            throw new IllegalStateException("Il passaggio è annullato");
        }
        if (ride.getFreeSeats() == 0) {
            LOG.warn("Richiesta rifiutata: il passaggio {} non ha posti liberi", route(ride));
            throw new IllegalStateException("Non ci sono posti liberi");
        }
        for (Booking existing : bookings) {
            if (existing.getRide() == ride && existing.getPassenger() == passenger && isActive(existing)) {
                LOG.warn("Richiesta rifiutata: il passeggero ha già una prenotazione sul passaggio {}", route(ride));
                throw new IllegalStateException("Il passeggero ha già una prenotazione per questo passaggio");
            }
        }
        Booking booking = new Booking(ride, passenger, days, LocalDateTime.now(clock));
        booking.setId(lastId.incrementAndGet());
        bookings.add(booking);
        LOG.info("Richiesta di un posto sul passaggio {} (giorni scelti: {})", route(ride), days.size());
        notifyObservers(booking, null);
        return booking;
    }

    /**
     * Il conducente accetta la richiesta: prima si controlla che ci sia ancora un posto libero, poi il posto
     * viene tolto dai posti liberi e la prenotazione diventa {@link BookingStatus#CONFIRMED} (requisito FUN.11).
     * Se i posti sono finiti, la richiesta resta nello stato {@link BookingStatus#REQUESTED}.
     *
     * @param booking la prenotazione da accettare
     * @throws IllegalArgumentException se la prenotazione manca o non è stata creata con questo servizio
     * @throws IllegalStateException se la prenotazione non è nello stato richiesta,
     *     o se il passaggio è annullato o non ha più posti liberi
     */
    public void accept(Booking booking) {
        BookingStatus previous = known(booking).getStatus();
        booking.confirm();
        LOG.info("Richiesta accettata sul passaggio {} (posti liberi: {})", route(booking.getRide()),
                booking.getRide().getFreeSeats());
        notifyObservers(booking, previous);
    }

    /**
     * Il conducente rifiuta la richiesta: la prenotazione diventa {@link BookingStatus#REJECTED}
     * (requisito FUN.11).
     *
     * @param booking la prenotazione da rifiutare
     * @throws IllegalArgumentException se la prenotazione manca o non è stata creata con questo servizio
     * @throws IllegalStateException se la prenotazione non è nello stato richiesta
     */
    public void reject(Booking booking) {
        BookingStatus previous = known(booking).getStatus();
        booking.reject();
        LOG.info("Richiesta rifiutata dal conducente sul passaggio {}", route(booking.getRide()));
        notifyObservers(booking, previous);
    }

    /**
     * Il passeggero annulla la sua prenotazione, che diventa {@link BookingStatus#CANCELLED}. Se era confermata,
     * il posto torna libero (requisito FUN.12). Che l'annullamento avvenga prima della partenza
     * lo controllano le pagine web.
     *
     * @param booking la prenotazione da annullare
     * @throws IllegalArgumentException se la prenotazione manca o non è stata creata con questo servizio
     * @throws IllegalStateException se la prenotazione non è nello stato richiesta o confermata
     */
    public void cancel(Booking booking) {
        BookingStatus previous = known(booking).getStatus();
        booking.cancel();
        LOG.info("Prenotazione annullata sul passaggio {} (stato di prima: {})", route(booking.getRide()), previous);
        notifyObservers(booking, previous);
    }

    /**
     * Annulla tutte le prenotazioni richieste o confermate di un passaggio già annullato (requisito FUN.14).
     * Si chiama dopo {@code RideService.cancelRide}, così il package {@code ride} non dipende da {@code booking}.
     * I posti delle prenotazioni confermate tornano liberi e gli osservatori avvisano i passeggeri.
     * Le prenotazioni già rifiutate, annullate o scadute non cambiano.
     *
     * @param ride il passaggio annullato
     * @throws IllegalArgumentException se il passaggio manca
     * @throws IllegalStateException se il passaggio non è stato annullato
     */
    public void cancelAllForRide(Ride ride) {
        if (ride == null) {
            throw new IllegalArgumentException("Il passaggio non può essere nullo");
        }
        if (ride.getStatus() != RideStatus.CANCELLED) {
            throw new IllegalStateException("Il passaggio non è annullato: prima va annullato il passaggio");
        }
        int cancelled = 0;
        for (Booking booking : bookings) {
            if (booking.getRide() == ride && isActive(booking)) {
                BookingStatus previous = booking.getStatus();
                booking.cancel();
                cancelled++;
                notifyObservers(booking, previous);
            }
        }
        LOG.info("Prenotazioni annullate per il passaggio {}: {}", route(ride), cancelled);
    }

    /**
     * Fa scadere le richieste che aspettano la risposta del conducente da 48 ore o più: diventano
     * {@link BookingStatus#EXPIRED} e gli osservatori avvisano (requisito FUN.15). Le altre prenotazioni
     * non cambiano. Non lo chiama nessuno da solo: lo dovrà far partire l'applicazione web a intervalli regolari.
     */
    public void expireOldRequests() {
        LocalDateTime now = LocalDateTime.now(clock);
        int expired = 0;
        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.REQUESTED
                    && !booking.getRequestedAt().plus(REQUEST_VALIDITY).isAfter(now)) {
                booking.expire();
                expired++;
                notifyObservers(booking, BookingStatus.REQUESTED);
            }
        }
        if (expired > 0) {
            LOG.info("Richieste scadute perché senza risposta da 48 ore: {}", expired);
        } else {
            LOG.debug("Nessuna richiesta da far scadere");
        }
    }

    /**
     * Restituisce le prenotazioni di un passaggio, in ordine di creazione, in qualsiasi stato.
     * Serve alla pagina "Richieste" del conducente (GUI.10).
     *
     * @param ride il passaggio
     * @return le prenotazioni del passaggio, non modificabili
     * @throws IllegalArgumentException se il passaggio manca
     */
    public List<Booking> getBookingsForRide(Ride ride) {
        if (ride == null) {
            throw new IllegalArgumentException("Il passaggio non può essere nullo");
        }
        return bookings.stream().filter(booking -> booking.getRide() == ride).toList();
    }

    /**
     * Restituisce le prenotazioni di un passeggero, in ordine di creazione, in qualsiasi stato.
     * Serve alla pagina "Le mie prenotazioni" del passeggero (GUI.9).
     *
     * @param passenger il passeggero
     * @return le prenotazioni del passeggero, non modificabili
     * @throws IllegalArgumentException se il passeggero manca
     */
    public List<Booking> getBookingsForPassenger(PassengerRole passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Il passeggero non può essere nullo");
        }
        return bookings.stream().filter(booking -> booking.getPassenger() == passenger).toList();
    }

    /**
     * Restituisce le prenotazioni di tutti i passaggi di un conducente, in ordine di creazione, in qualsiasi
     * stato. Serve alla pagina "Richieste" del conducente (GUI.10).
     *
     * @param driver il conducente
     * @return le prenotazioni sui suoi passaggi, non modificabili
     * @throws IllegalArgumentException se il conducente manca
     */
    public List<Booking> getBookingsForDriver(DriverRole driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Il conducente non può essere nullo");
        }
        return bookings.stream().filter(booking -> booking.getRide().getDriver() == driver).toList();
    }

    private Booking known(Booking booking) {
        if (booking == null || !bookings.contains(booking)) {
            throw new IllegalArgumentException("La prenotazione non è stata creata con questo servizio");
        }
        return booking;
    }

    private static boolean isActive(Booking booking) {
        return booking.getStatus() == BookingStatus.REQUESTED || booking.getStatus() == BookingStatus.CONFIRMED;
    }

    /** Descrive la tratta di un passaggio per i messaggi di log, per esempio "Seriate-Dalmine". */
    private static String route(Ride ride) {
        return ride.getDepartureZone().getName() + "-" + ride.getArrivalZone().getName();
    }

    private void notifyObservers(Booking booking, BookingStatus previous) {
        LOG.debug("Avviso gli osservatori ({}): la prenotazione passa da {} a {}", observers.size(), previous,
                booking.getStatus());
        for (BookingObserver observer : observers) {
            observer.onStatusChanged(booking, previous);
        }
    }
}