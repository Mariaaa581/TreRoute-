package it.unibg.viavai.ride;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

/**
 * Costruisce un {@link Ride} un pezzo alla volta e controlla i dati prima di crearlo
 * (design pattern Builder). Il controllo del prezzo massimo lo fa invece {@link RideService}.
 * Si scrive così: {@code new RideBuilder().driver(d).vehicle(v).route(a, b)...build()}.
 */
public class RideBuilder {

    /** Il conducente. */
    private DriverRole driver;

    /** Il veicolo. */
    private Vehicle vehicle;

    /** La zona di partenza. */
    private Zone departureZone;

    /** La zona di arrivo. */
    private Zone arrivalZone;

    /** L'orario di partenza. */
    private LocalTime departureTime;

    /** I giorni della settimana. */
    private Set<DayOfWeek> weekDays;

    /** I posti offerti. */
    private int offeredSeats;

    /** Il prezzo per persona. */
    private BigDecimal price;

    /** Il punto d'incontro. */
    private String meetingPoint;

    /** Le note. */
    private String notes;

    /** I pedaggi. */
    private String tolls;

    /** I bagagli. */
    private String luggage;

    /**
     * Crea un costruttore di passaggi vuoto.
     */
    public RideBuilder() {
    }

    /**
     * Sceglie il conducente.
     *
     * @param driver il conducente che offre il passaggio
     * @return questo costruttore, per continuare
     */
    public RideBuilder driver(DriverRole driver) {
        this.driver = driver;
        return this;
    }

    /**
     * Sceglie il veicolo, che deve essere uno di quelli del conducente (requisito FUN.5).
     *
     * @param vehicle il veicolo del conducente
     * @return questo costruttore, per continuare
     */
    public RideBuilder vehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
        return this;
    }

    /**
     * Sceglie la zona di partenza e quella di arrivo.
     *
     * @param from la zona di partenza
     * @param to la zona di arrivo
     * @return questo costruttore, per continuare
     */
    public RideBuilder route(Zone from, Zone to) {
        this.departureZone = from;
        this.arrivalZone = to;
        return this;
    }

    /**
     * Sceglie l'orario e i giorni della settimana, almeno uno (requisito FUN.5).
     *
     * @param time l'orario di partenza
     * @param days i giorni della settimana in cui si parte
     * @return questo costruttore, per continuare
     */
    public RideBuilder schedule(LocalTime time, Set<DayOfWeek> days) {
        this.departureTime = time;
        this.weekDays = days;
        return this;
    }

    /**
     * Sceglie i posti offerti: almeno 1 e al massimo i posti del veicolo meno uno (requisito FUN.8).
     *
     * @param seats i posti offerti
     * @return questo costruttore, per continuare
     */
    public RideBuilder offeredSeats(int seats) {
        this.offeredSeats = seats;
        return this;
    }

    /**
     * Sceglie il prezzo per persona, non negativo (requisito FUN.7).
     *
     * @param price il prezzo in euro
     * @return questo costruttore, per continuare
     */
    public RideBuilder price(BigDecimal price) {
        this.price = price;
        return this;
    }

    /**
     * Indica il punto d'incontro (facoltativo).
     *
     * @param text il punto d'incontro
     * @return questo costruttore, per continuare
     */
    public RideBuilder meetingPoint(String text) {
        this.meetingPoint = text;
        return this;
    }

    /**
     * Aggiunge delle note (facoltative).
     *
     * @param text le note del conducente
     * @return questo costruttore, per continuare
     */
    public RideBuilder notes(String text) {
        this.notes = text;
        return this;
    }

    /**
     * Indica i pedaggi (facoltativo).
     *
     * @param text i pedaggi
     * @return questo costruttore, per continuare
     */
    public RideBuilder tolls(String text) {
        this.tolls = text;
        return this;
    }

    /**
     * Indica le informazioni sui bagagli (facoltativo).
     *
     * @param text i bagagli
     * @return questo costruttore, per continuare
     */
    public RideBuilder luggage(String text) {
        this.luggage = text;
        return this;
    }

    /**
     * Controlla i dati e crea il passaggio, con tutti i posti offerti ancora liberi.
     *
     * @return il nuovo passaggio
     * @throws IllegalArgumentException se manca un dato obbligatorio, se il veicolo non è del conducente,
     *     se i giorni sono vuoti, se i posti offerti non sono tra 1 e i posti del veicolo meno uno,
     *     o se il prezzo è negativo
     */
    public Ride build() {
        if (driver == null || vehicle == null) {
            throw new IllegalArgumentException("Servono il conducente e il veicolo");
        }
        if (departureZone == null || arrivalZone == null) {
            throw new IllegalArgumentException("Servono la zona di partenza e quella di arrivo");
        }
        if (departureTime == null) {
            throw new IllegalArgumentException("Serve l'orario di partenza");
        }
        if (weekDays == null || weekDays.isEmpty()) {
            throw new IllegalArgumentException("Serve almeno un giorno della settimana");
        }
        if (price == null) {
            throw new IllegalArgumentException("Serve il prezzo");
        }
        if (!driver.getVehicles().contains(vehicle)) {
            throw new IllegalArgumentException("Il veicolo non è uno di quelli del conducente");
        }
        int maxSeats = vehicle.getSeats() - 1;
        if (offeredSeats < 1 || offeredSeats > maxSeats) {
            throw new IllegalArgumentException("I posti offerti devono essere da 1 a " + maxSeats);
        }
        if (price.signum() < 0) {
            throw new IllegalArgumentException("Il prezzo non può essere negativo");
        }
        return new Ride(driver, vehicle, departureZone, arrivalZone, departureTime, weekDays, offeredSeats,
                price, meetingPoint, notes, tolls, luggage);
    }
}