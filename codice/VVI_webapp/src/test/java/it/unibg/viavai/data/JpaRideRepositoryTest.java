package it.unibg.viavai.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Passaggi nel database H2 vero dell'applicazione. Ogni prova registra un conducente con un'email diversa,
 * perché i dati restano finché l'applicazione di test è accesa.
 */
@SpringBootTest
class JpaRideRepositoryTest {

    private static final Set<DayOfWeek> LUNEDI_E_VENERDI = Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);

    @Autowired
    private UserService userService;

    @Autowired
    private RideService rideService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private RideJpaRepository rides;

    @Autowired
    private UserJpaRepository users;

    @Autowired
    private VehicleJpaRepository vehicles;

    private DriverRole conducente(String email) {
        DriverRole driver = new DriverRole();
        userService.register(new User("Marco", "Rossi", email, "cifrata"), driver);
        userService.addVehicle(driver, new Vehicle("Fiat Panda", "AB123CD", 5));
        return driver;
    }

    private RideBuilder passaggio(DriverRole driver) {
        Zone partenza = new Zone("Seriate");
        Zone arrivo = new Zone("Dalmine");
        return new RideBuilder()
                .driver(driver)
                .vehicle(driver.getVehicles().get(0))
                .route(partenza, arrivo)
                .schedule(LocalTime.of(7, 45), LUNEDI_E_VENERDI)
                .offeredSeats(3)
                .price(rideService.maxPrice(partenza, arrivo, 3))
                .meetingPoint("Parcheggio della stazione")
                .notes("Si parte puntuali");
    }

    private Ride pubblica(String email) {
        return rideService.publishRide(passaggio(conducente(email)).build());
    }

    private RideEntity riga(Ride ride) {
        return rides.findById(ride.getId()).orElseThrow();
    }

    /** Un secondo repository che non ha ancora nessun passaggio in memoria: quello che trova viene dal database. */
    private JpaRideRepository nuovoRepository() {
        return new JpaRideRepository(rides, users, vehicles, userService);
    }

    @Test
    void pubblicareScriveUnaRigaNelDatabase() {
        Ride ride = pubblica("riga.passaggi@example.com");

        RideEntity row = riga(ride);
        assertEquals("Seriate", row.getDepartureZone());
        assertEquals("Dalmine", row.getArrivalZone());
        assertEquals(LocalTime.of(7, 45), row.getDepartureTime());
        assertEquals(LUNEDI_E_VENERDI, row.getWeekDays());
        assertEquals(3, row.getOfferedSeats());
        assertEquals(3, row.getFreeSeats());
        assertEquals(0, ride.getPrice().compareTo(row.getPrice()));
        assertEquals(RideStatus.ACTIVE, row.getStatus());
        assertEquals("riga.passaggi@example.com", row.getDriver().getEmail());
        assertEquals(ride.getVehicle().getId(), row.getVehicle().getId());
    }

    @Test
    void unPassaggioRilettoDalDatabaseHaGliStessiDati() {
        Ride ride = pubblica("riletto.passaggi@example.com");

        Ride riletto = nuovoRepository().findById(ride.getId()).orElseThrow();

        assertNotSame(ride, riletto);
        assertEquals(ride.getId(), riletto.getId());
        assertSame(ride.getDriver(), riletto.getDriver());
        assertSame(ride.getVehicle(), riletto.getVehicle());
        assertEquals(ride.getDepartureZone(), riletto.getDepartureZone());
        assertEquals(ride.getArrivalZone(), riletto.getArrivalZone());
        assertEquals(ride.getDepartureTime(), riletto.getDepartureTime());
        assertEquals(ride.getWeekDays(), riletto.getWeekDays());
        assertEquals(3, riletto.getFreeSeats());
        assertEquals(0, ride.getPrice().compareTo(riletto.getPrice()));
        assertEquals("Parcheggio della stazione", riletto.getMeetingPoint());
        assertEquals("Si parte puntuali", riletto.getNotes());
        assertNull(riletto.getTolls());
        assertEquals(RideStatus.ACTIVE, riletto.getStatus());
    }

    @Test
    void loStessoPassaggioTornaSempreComeLoStessoOggetto() {
        Ride ride = pubblica("stesso.passaggi@example.com");
        JpaRideRepository altro = nuovoRepository();

        assertSame(ride, rideService.findById(ride.getId()).orElseThrow());
        assertSame(altro.findById(ride.getId()).orElseThrow(), altro.findById(ride.getId()).orElseThrow());
    }

    @Test
    void iPostiLiberiNelDatabaseSeguonoLePrenotazioni() {
        Ride ride = pubblica("posti.passaggi@example.com");
        Booking booking = bookingService.requestSeat(ride, new PassengerRole(), LUNEDI_E_VENERDI);

        bookingService.accept(booking);
        assertEquals(2, riga(ride).getFreeSeats());

        bookingService.cancel(booking);
        assertEquals(3, riga(ride).getFreeSeats());
    }

    @Test
    void annullareIlPassaggioCambiaLoStatoNelDatabase() {
        Ride ride = pubblica("annullato.passaggi@example.com");

        rideService.cancelRide(ride);

        assertEquals(RideStatus.CANCELLED, riga(ride).getStatus());
        assertEquals(RideStatus.CANCELLED,
                nuovoRepository().findById(ride.getId()).orElseThrow().getStatus());
    }

    @Test
    void unConducenteNonRegistratoNonPuoPubblicare() {
        DriverRole driver = new DriverRole();
        driver.addVehicle(new Vehicle("Fiat Panda", "AB123CD", 5));
        Ride ride = passaggio(driver).build();
        long righe = rides.count();

        assertThrows(IllegalArgumentException.class, () -> rideService.publishRide(ride));

        assertEquals(righe, rides.count());
        assertNull(ride.getId());
    }

    @Test
    void unIdentificativoCheNonCeNonTrovaNiente() {
        assertTrue(rideService.findById(-1L).isEmpty());
        assertTrue(rideService.findById(null).isEmpty());
    }
}