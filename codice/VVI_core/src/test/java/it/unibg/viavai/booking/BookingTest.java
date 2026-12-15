package it.unibg.viavai.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingTest {

    private static final LocalDateTime REQUESTED_AT = LocalDateTime.of(2026, 12, 14, 10, 0);

    private Ride ride;
    private PassengerRole passenger;
    private Booking booking;

    @BeforeEach
    void creaUnPassaggioConDuePostiELaPrenotazione() {
        DriverRole driver = new DriverRole();
        Vehicle car = new Vehicle("Fiat Panda", "AB123CD", 5);
        driver.addVehicle(car);
        ride = new RideBuilder()
                .driver(driver)
                .vehicle(car)
                .route(new Zone("Seriate"), new Zone("Dalmine"))
                .schedule(LocalTime.of(7, 30), Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
                .offeredSeats(2)
                .price(new BigDecimal("0.50"))
                .build();
        passenger = new PassengerRole();
        booking = nuovaPrenotazione();
    }

    private Booking nuovaPrenotazione() {
        return new Booking(ride, passenger, Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), REQUESTED_AT);
    }

    @Test
    void laNuovaPrenotazioneEInStatoRichiesta() {
        assertEquals(BookingStatus.REQUESTED, booking.getStatus());
        assertSame(ride, booking.getRide());
        assertSame(passenger, booking.getPassenger());
        assertEquals(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), booking.getDays());
        assertEquals(REQUESTED_AT, booking.getRequestedAt());
        assertNull(booking.getId());
    }

    @Test
    void iGiorniPrenotatiNonSiModificanoDallEsterno() {
        Set<DayOfWeek> days = new HashSet<>(Set.of(DayOfWeek.MONDAY));
        Booking prenotazione = new Booking(ride, passenger, days, REQUESTED_AT);

        days.add(DayOfWeek.WEDNESDAY);

        assertEquals(Set.of(DayOfWeek.MONDAY), prenotazione.getDays());
        assertThrows(UnsupportedOperationException.class, () -> prenotazione.getDays().add(DayOfWeek.WEDNESDAY));
    }

    @Test
    void confermareTogliUnPostoELaPortaInConfermata() {
        booking.confirm();

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(1, ride.getFreeSeats());
    }

    @Test
    void senzaPostiLiberiNonSiConfermaELaRichiestaResta() {
        ride.takeSeat();
        ride.takeSeat();

        assertThrows(IllegalStateException.class, () -> booking.confirm());

        assertEquals(BookingStatus.REQUESTED, booking.getStatus());
        assertEquals(0, ride.getFreeSeats());
    }

    @Test
    void suUnPassaggioAnnullatoNonSiConferma() {
        ride.cancel();

        assertThrows(IllegalStateException.class, () -> booking.confirm());

        assertEquals(BookingStatus.REQUESTED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void unaPrenotazioneGiaConfermataNonSiConfermaDiNuovo() {
        booking.confirm();

        assertThrows(IllegalStateException.class, () -> booking.confirm());

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(1, ride.getFreeSeats());
    }

    @Test
    void rifiutareLaPortaInRifiutataSenzaToccareIPosti() {
        booking.reject();

        assertEquals(BookingStatus.REJECTED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void unaPrenotazioneConfermataNonSiRifiuta() {
        booking.confirm();

        assertThrows(IllegalStateException.class, () -> booking.reject());

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(1, ride.getFreeSeats());
    }

    @Test
    void annullareUnaRichiestaNonCambiaIPosti() {
        booking.cancel();

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void annullareUnaPrenotazioneConfermataLiberaIlPosto() {
        booking.confirm();

        booking.cancel();

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void seIlPassaggioEAnnullatoSiPuoAncoraAnnullareUnaPrenotazioneConfermata() {
        booking.confirm();
        ride.cancel();

        booking.cancel();

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void scadereLaPortaInScadutaSenzaToccareIPosti() {
        booking.expire();

        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void unaPrenotazioneConfermataNonScade() {
        booking.confirm();

        assertThrows(IllegalStateException.class, () -> booking.expire());

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    void dopoUnoStatoFinaleNonSiPuoPiuFareNiente() {
        Booking rifiutata = nuovaPrenotazione();
        rifiutata.reject();
        Booking annullata = nuovaPrenotazione();
        annullata.cancel();
        Booking scaduta = nuovaPrenotazione();
        scaduta.expire();

        for (Booking finale : List.of(rifiutata, annullata, scaduta)) {
            BookingStatus stato = finale.getStatus();
            assertThrows(IllegalStateException.class, () -> finale.confirm());
            assertThrows(IllegalStateException.class, () -> finale.reject());
            assertThrows(IllegalStateException.class, () -> finale.cancel());
            assertThrows(IllegalStateException.class, () -> finale.expire());
            assertEquals(stato, finale.getStatus());
        }
        assertEquals(2, ride.getFreeSeats());
    }
}