package it.unibg.viavai.ride;

import it.unibg.viavai.user.DriverRole;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Servizio dei passaggi: li pubblica controllando il prezzo, li cerca e li annulla
 * (requisiti FUN.5, FUN.6, FUN.7, FUN.9 e FUN.14). Per ora i passaggi restano in memoria.
 * Quando arriverà il database, cambierà solo il modo di salvarli.
 */
public class RideService {

    /** Il registro dei messaggi di log di questo servizio (NFR.8). */
    private static final Logger LOG = LogManager.getLogger(RideService.class);

    /** Minuti che devono passare tra la partenza del primo passaggio trovato e quella del secondo (FUN.9). */
    private static final long MINUTES_BETWEEN_RESULTS = 30;

    /** La regola che calcola il prezzo massimo. */
    private final PricingStrategy pricingStrategy;

    /** Le distanze tra le zone. */
    private final ZoneDistanceTable zoneDistances;

    /** I passaggi pubblicati, anche quelli annullati. */
    private final List<Ride> rides = new CopyOnWriteArrayList<>();

    /** L'ultimo identificativo dato a un passaggio. */
    private final AtomicLong lastId = new AtomicLong();

    /**
     * Crea il servizio con la regola di condivisione delle spese (0,20 € al chilometro)
     * e con l'unica tabella delle distanze dell'applicazione.
     */
    public RideService() {
        this(new CostSharingPricingStrategy(), ZoneDistanceTable.getInstance());
    }

    /**
     * Crea il servizio con una regola dei prezzi e una tabella delle distanze a scelta.
     *
     * @param pricingStrategy la regola che calcola il prezzo massimo
     * @param zoneDistances la tabella delle distanze tra le zone
     * @throws IllegalArgumentException se la regola o la tabella mancano
     */
    public RideService(PricingStrategy pricingStrategy, ZoneDistanceTable zoneDistances) {
        if (pricingStrategy == null || zoneDistances == null) {
            throw new IllegalArgumentException("Servono la regola dei prezzi e la tabella delle distanze");
        }
        this.pricingStrategy = pricingStrategy;
        this.zoneDistances = zoneDistances;
    }

    /**
     * Pubblica un passaggio, se il prezzo non supera il massimo: un prezzo uguale al massimo va bene
     * (requisiti FUN.5 e FUN.7).
     *
     * @param ride il passaggio da pubblicare
     * @return il passaggio pubblicato
     * @throws IllegalArgumentException se il passaggio manca, è già stato pubblicato,
     *     o se il prezzo supera il massimo consentito
     */
    public Ride publishRide(Ride ride) {
        if (ride == null) {
            throw new IllegalArgumentException("Il passaggio non può essere nullo");
        }
        if (rides.contains(ride)) {
            throw new IllegalArgumentException("Il passaggio è già stato pubblicato");
        }
        BigDecimal max = maxPrice(ride.getDepartureZone(), ride.getArrivalZone(), ride.getOfferedSeats());
        if (ride.getPrice().compareTo(max) > 0) {
            LOG.warn("Passaggio rifiutato: il prezzo di {} € supera il massimo consentito di {} €",
                    ride.getPrice(), max);
            throw new IllegalArgumentException("Il prezzo supera il massimo consentito di " + max + " €");
        }
        ride.setId(lastId.incrementAndGet());
        rides.add(ride);
        LOG.info("Pubblicato un passaggio {} (posti: {}, prezzo: {} €)", route(ride), ride.getOfferedSeats(),
                ride.getPrice());
        return ride;
    }

    /**
     * Cerca i passaggi con almeno un posto libero, dall'orario cercato in poi, in ordine di orario.
     * Ne mostra al massimo due: il primo è il più vicino all'orario cercato, il secondo è il primo che parte
     * almeno 30 minuti dopo il primo (30 minuti esatti vanno bene) (requisito FUN.9).
     *
     * @param from la zona di partenza
     * @param to la zona di arrivo
     * @param day il giorno della settimana
     * @param time l'orario cercato
     * @return da zero a due passaggi, in ordine di orario
     * @throws IllegalArgumentException se manca la zona di partenza, quella di arrivo, il giorno o l'orario
     */
    public List<Ride> search(Zone from, Zone to, DayOfWeek day, LocalTime time) {
        if (from == null || to == null || day == null || time == null) {
            throw new IllegalArgumentException("Servono zona di partenza, zona di arrivo, giorno e orario");
        }
        List<Ride> candidates = rides.stream()
                .filter(ride -> ride.getStatus() == RideStatus.ACTIVE)
                .filter(ride -> ride.getFreeSeats() > 0)
                .filter(ride -> ride.getDepartureZone().equals(from) && ride.getArrivalZone().equals(to))
                .filter(ride -> ride.getWeekDays().contains(day))
                .filter(ride -> !ride.getDepartureTime().isBefore(time))
                .sorted(Comparator.comparing(Ride::getDepartureTime))
                .toList();
        List<Ride> results = new ArrayList<>();
        if (candidates.isEmpty()) {
            LOG.debug("Ricerca {}-{}: nessun passaggio trovato", from.getName(), to.getName());
            return results;
        }
        Ride first = candidates.get(0);
        results.add(first);
        for (Ride ride : candidates) {
            long minutes = Duration.between(first.getDepartureTime(), ride.getDepartureTime()).toMinutes();
            if (minutes >= MINUTES_BETWEEN_RESULTS) {
                results.add(ride);
                break;
            }
        }
        LOG.debug("Ricerca {}-{}: passaggi trovati: {}", from.getName(), to.getName(), results.size());
        return results;
    }

    /**
     * Calcola il prezzo massimo per persona di un passaggio (requisito FUN.6): le persone in auto
     * sono i posti offerti più il conducente.
     *
     * @param from la zona di partenza
     * @param to la zona di arrivo
     * @param offeredSeats i posti offerti, almeno 1
     * @return il prezzo massimo per persona, in euro
     * @throws IllegalArgumentException se mancano le zone, se la distanza non è nella tabella
     *     o se i posti offerti sono meno di 1
     */
    public BigDecimal maxPrice(Zone from, Zone to, int offeredSeats) {
        if (offeredSeats < 1) {
            throw new IllegalArgumentException("I posti offerti sono almeno 1");
        }
        BigDecimal km = zoneDistances.getKm(from, to);
        return pricingStrategy.maxPrice(km, offeredSeats + 1);
    }

    /**
     * Annulla un passaggio pubblicato (requisito FUN.14). Le prenotazioni collegate le annulla
     * {@code BookingService}; chi può annullare il passaggio (solo il suo conducente) si controlla
     * nelle pagine web.
     *
     * @param ride il passaggio da annullare
     * @throws IllegalArgumentException se il passaggio manca o non è stato pubblicato con questo servizio
     */
    public void cancelRide(Ride ride) {
        if (ride == null || !rides.contains(ride)) {
            throw new IllegalArgumentException("Il passaggio non è stato pubblicato");
        }
        ride.cancel();
        LOG.info("Annullato il passaggio {}", route(ride));
    }

    /**
     * Cerca un passaggio pubblicato dal suo identificativo. Serve alla pagina di dettaglio (GUI.8).
     *
     * @param id l'identificativo del passaggio
     * @return il passaggio, anche se annullato, oppure vuoto se non c'è
     */
    public Optional<Ride> findById(Long id) {
        return rides.stream().filter(ride -> ride.getId().equals(id)).findFirst();
    }

    /**
     * Restituisce i passaggi pubblicati da un conducente, anche quelli annullati, in ordine di orario
     * (requisito GUI.13).
     *
     * @param driver il conducente
     * @return i suoi passaggi, forse nessuno
     * @throws IllegalArgumentException se il conducente manca
     */
    public List<Ride> getRidesForDriver(DriverRole driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Il conducente non può essere nullo");
        }
        return rides.stream()
                .filter(ride -> ride.getDriver() == driver)
                .sorted(Comparator.comparing(Ride::getDepartureTime))
                .toList();
    }

    /** Descrive la tratta di un passaggio per i messaggi di log, per esempio "Seriate-Dalmine". */
    private static String route(Ride ride) {
        return ride.getDepartureZone().getName() + "-" + ride.getArrivalZone().getName();
    }
}