package it.unibg.viavai.data;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Riga della tabella dei passaggi. Ogni passaggio è di un conducente e di un suo veicolo (requisito FUN.5);
 * i giorni della settimana stanno in una tabella a parte.
 */
@Entity
@Table(name = "rides")
public class RideEntity {

    /** Quanti caratteri possono avere il punto d'incontro, le note, i pedaggi e i bagagli. */
    private static final int TEXT_LENGTH = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Il conducente che offre il passaggio. */
    @ManyToOne(optional = false)
    private UserEntity driver;

    /** Il veicolo con cui si fa il viaggio. */
    @ManyToOne(optional = false)
    private VehicleEntity vehicle;

    @Column(nullable = false)
    private String departureZone;

    @Column(nullable = false)
    private String arrivalZone;

    @Column(nullable = false)
    private LocalTime departureTime;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ride_week_days")
    @Enumerated(EnumType.STRING)
    @Column(name = "week_day", nullable = false)
    private Set<DayOfWeek> weekDays = new HashSet<>();

    @Column(nullable = false)
    private int offeredSeats;

    /** I posti ancora liberi: cambiano quando una richiesta viene accettata o annullata. */
    @Column(nullable = false)
    private int freeSeats;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal price;

    @Column(length = TEXT_LENGTH)
    private String meetingPoint;

    @Column(length = TEXT_LENGTH)
    private String notes;

    @Column(length = TEXT_LENGTH)
    private String tolls;

    @Column(length = TEXT_LENGTH)
    private String luggage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RideStatus status;

    /** Costruttore richiesto da JPA. */
    protected RideEntity() {
    }

    /**
     * Crea la riga di un passaggio nuovo.
     *
     * @param ride il passaggio
     * @param driver il conducente
     * @param vehicle il veicolo
     */
    public RideEntity(Ride ride, UserEntity driver, VehicleEntity vehicle) {
        this.driver = driver;
        this.vehicle = vehicle;
        this.departureZone = ride.getDepartureZone().getName();
        this.arrivalZone = ride.getArrivalZone().getName();
        this.departureTime = ride.getDepartureTime();
        this.weekDays.addAll(ride.getWeekDays());
        this.offeredSeats = ride.getOfferedSeats();
        this.price = ride.getPrice();
        this.meetingPoint = ride.getMeetingPoint();
        this.notes = ride.getNotes();
        this.tolls = ride.getTolls();
        this.luggage = ride.getLuggage();
        update(ride);
    }

    /**
     * Aggiorna quello che di un passaggio pubblicato può cambiare: i posti liberi e lo stato.
     *
     * @param ride il passaggio
     */
    public void update(Ride ride) {
        this.freeSeats = ride.getFreeSeats();
        this.status = ride.getStatus();
    }

    /** @return identificativo */
    public Long getId() {
        return id;
    }

    /** @return il conducente */
    public UserEntity getDriver() {
        return driver;
    }

    /** @return il veicolo */
    public VehicleEntity getVehicle() {
        return vehicle;
    }

    /** @return nome della zona di partenza */
    public String getDepartureZone() {
        return departureZone;
    }

    /** @return nome della zona di arrivo */
    public String getArrivalZone() {
        return arrivalZone;
    }

    /** @return orario di partenza */
    public LocalTime getDepartureTime() {
        return departureTime;
    }

    /** @return giorni della settimana */
    public Set<DayOfWeek> getWeekDays() {
        return weekDays;
    }

    /** @return posti offerti */
    public int getOfferedSeats() {
        return offeredSeats;
    }

    /** @return posti liberi */
    public int getFreeSeats() {
        return freeSeats;
    }

    /** @return prezzo per persona, in euro */
    public BigDecimal getPrice() {
        return price;
    }

    /** @return punto d'incontro, o null */
    public String getMeetingPoint() {
        return meetingPoint;
    }

    /** @return note, o null */
    public String getNotes() {
        return notes;
    }

    /** @return pedaggi, o null */
    public String getTolls() {
        return tolls;
    }

    /** @return bagagli, o null */
    public String getLuggage() {
        return luggage;
    }

    /** @return stato */
    public RideStatus getStatus() {
        return status;
    }
}