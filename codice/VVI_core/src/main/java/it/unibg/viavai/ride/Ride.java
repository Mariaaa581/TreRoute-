package it.unibg.viavai.ride;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Un passaggio ricorrente: il conducente lo pubblica una volta sola e vale ogni settimana, nei giorni scelti
 * (requisito FUN.5). Si crea con {@link RideBuilder}, che controlla i dati.
 */
public class Ride {

    /** Identificativo del passaggio, assegnato quando viene pubblicato. */
    private Long id;

    /** Il conducente che offre il passaggio. */
    private final DriverRole driver;

    /** Il veicolo del conducente con cui si fa il viaggio. */
    private final Vehicle vehicle;

    /** La zona da cui si parte. */
    private final Zone departureZone;

    /** La zona in cui si arriva. */
    private final Zone arrivalZone;

    /** L'orario di partenza. */
    private final LocalTime departureTime;

    /** I giorni della settimana in cui si parte. */
    private final Set<DayOfWeek> weekDays;

    /** I posti offerti dal conducente. */
    private final int offeredSeats;

    /** I posti offerti che non sono ancora stati presi. */
    private int freeSeats;

    /** Il prezzo per persona, in euro. */
    private final BigDecimal price;

    /** Il punto d'incontro (facoltativo). */
    private final String meetingPoint;

    /** Le note del conducente (facoltative). */
    private final String notes;

    /** I pedaggi (facoltativi). */
    private final String tolls;

    /** Le informazioni sui bagagli (facoltative). */
    private final String luggage;

    /** Lo stato del passaggio. */
    private RideStatus status = RideStatus.ACTIVE;

    /**
     * Crea un passaggio con tutti i posti liberi. Lo usa solo {@link RideBuilder}, dopo aver controllato i dati.
     *
     * @param driver il conducente
     * @param vehicle il veicolo
     * @param departureZone la zona di partenza
     * @param arrivalZone la zona di arrivo
     * @param departureTime l'orario di partenza
     * @param weekDays i giorni della settimana
     * @param offeredSeats i posti offerti
     * @param price il prezzo per persona
     * @param meetingPoint il punto d'incontro, o null
     * @param notes le note, o null
     * @param tolls i pedaggi, o null
     * @param luggage i bagagli, o null
     */
    Ride(DriverRole driver, Vehicle vehicle, Zone departureZone, Zone arrivalZone, LocalTime departureTime,
            Set<DayOfWeek> weekDays, int offeredSeats, BigDecimal price, String meetingPoint, String notes,
            String tolls, String luggage) {
        this.driver = driver;
        this.vehicle = vehicle;
        this.departureZone = departureZone;
        this.arrivalZone = arrivalZone;
        this.departureTime = departureTime;
        EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        days.addAll(weekDays);
        this.weekDays = Collections.unmodifiableSet(days);
        this.offeredSeats = offeredSeats;
        this.freeSeats = offeredSeats;
        this.price = price;
        this.meetingPoint = meetingPoint;
        this.notes = notes;
        this.tolls = tolls;
        this.luggage = luggage;
    }

    /**
     * Prende un posto: i posti liberi diminuiscono di uno (requisiti FUN.10 e FUN.11).
     *
     * @throws IllegalStateException se il passaggio è annullato o non ci sono posti liberi
     */
    public void takeSeat() {
        if (status != RideStatus.ACTIVE) {
            throw new IllegalStateException("Il passaggio è annullato");
        }
        if (freeSeats == 0) {
            throw new IllegalStateException("Non ci sono posti liberi");
        }
        freeSeats--;
    }

    /**
     * Libera un posto: i posti liberi aumentano di uno (requisito FUN.12).
     *
     * @throws IllegalStateException se tutti i posti sono già liberi
     */
    public void releaseSeat() {
        if (freeSeats == offeredSeats) {
            throw new IllegalStateException("Tutti i posti sono già liberi");
        }
        freeSeats++;
    }

    /**
     * Annulla il passaggio (requisito FUN.14). Se è già annullato non cambia nulla.
     */
    public void cancel() {
        status = RideStatus.CANCELLED;
    }

    /**
     * Restituisce l'identificativo del passaggio.
     *
     * @return l'identificativo, oppure null se il passaggio non è ancora stato pubblicato
     */
    public Long getId() {
        return id;
    }

    /**
     * Assegna l'identificativo: lo fa chi salva il passaggio ({@link RideRepository}).
     *
     * @param id l'identificativo
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Rimette i posti liberi e lo stato salvati: serve a chi rilegge il passaggio dal database.
     *
     * @param savedFreeSeats i posti liberi salvati, da 0 ai posti offerti
     * @param savedStatus lo stato salvato
     * @throws IllegalArgumentException se i posti liberi non vanno bene o se manca lo stato
     */
    public void restore(int savedFreeSeats, RideStatus savedStatus) {
        if (savedFreeSeats < 0 || savedFreeSeats > offeredSeats || savedStatus == null) {
            throw new IllegalArgumentException("Servono lo stato e da 0 a " + offeredSeats + " posti liberi");
        }
        freeSeats = savedFreeSeats;
        status = savedStatus;
    }

    /**
     * Restituisce il conducente.
     *
     * @return il ruolo del conducente che offre il passaggio
     */
    public DriverRole getDriver() {
        return driver;
    }

    /**
     * Restituisce il veicolo.
     *
     * @return il veicolo del conducente usato per il viaggio
     */
    public Vehicle getVehicle() {
        return vehicle;
    }

    /**
     * Restituisce la zona di partenza.
     *
     * @return la zona da cui si parte
     */
    public Zone getDepartureZone() {
        return departureZone;
    }

    /**
     * Restituisce la zona di arrivo.
     *
     * @return la zona in cui si arriva
     */
    public Zone getArrivalZone() {
        return arrivalZone;
    }

    /**
     * Restituisce l'orario di partenza.
     *
     * @return l'orario di partenza
     */
    public LocalTime getDepartureTime() {
        return departureTime;
    }

    /**
     * Restituisce i giorni della settimana in cui si parte.
     *
     * @return i giorni, non modificabili dall'esterno
     */
    public Set<DayOfWeek> getWeekDays() {
        return weekDays;
    }

    /**
     * Restituisce i posti offerti dal conducente.
     *
     * @return i posti offerti
     */
    public int getOfferedSeats() {
        return offeredSeats;
    }

    /**
     * Restituisce i posti liberi.
     *
     * @return i posti offerti che non sono ancora stati presi
     */
    public int getFreeSeats() {
        return freeSeats;
    }

    /**
     * Restituisce il prezzo per persona.
     *
     * @return il prezzo in euro
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * Restituisce il punto d'incontro.
     *
     * @return il punto d'incontro, oppure null se non è stato indicato
     */
    public String getMeetingPoint() {
        return meetingPoint;
    }

    /**
     * Restituisce le note del conducente.
     *
     * @return le note, oppure null se non ci sono
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Restituisce i pedaggi.
     *
     * @return i pedaggi, oppure null se non sono stati indicati
     */
    public String getTolls() {
        return tolls;
    }

    /**
     * Restituisce le informazioni sui bagagli.
     *
     * @return i bagagli, oppure null se non sono stati indicati
     */
    public String getLuggage() {
        return luggage;
    }

    /**
     * Restituisce lo stato del passaggio.
     *
     * @return {@link RideStatus#ACTIVE} o {@link RideStatus#CANCELLED}
     */
    public RideStatus getStatus() {
        return status;
    }
}