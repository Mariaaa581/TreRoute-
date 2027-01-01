package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.BookingStatus;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.config.ScheduledTaskHolder;

/**
 * Prova il timer della scadenza delle richieste (FUN.15). Per non aspettare 48 ore, il servizio delle
 * prenotazioni di questi test ha un orologio che si può far andare avanti.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RequestExpiryTaskTest {

    /** Un orologio che si può far andare avanti. */
    private static class TestClock extends Clock {

        private Instant instant = Instant.parse("2026-12-14T10:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }

        void advance(Duration duration) {
            instant = instant.plus(duration);
        }
    }

    @Autowired
    private List<ScheduledTaskHolder> scheduledTaskHolders;

    private static Booking richiesta(BookingService bookingService) {
        DriverRole guida = new DriverRole();
        Vehicle auto = new Vehicle("Fiat Panda", "EX001AA", 5);
        guida.addVehicle(auto);
        Ride passaggio = new RideBuilder()
                .driver(guida)
                .vehicle(auto)
                .route(new Zone("Seriate"), new Zone("Dalmine"))
                .schedule(LocalTime.of(7, 30), Set.of(DayOfWeek.MONDAY))
                .offeredSeats(2)
                .price(new BigDecimal("0.50"))
                .build();
        return bookingService.requestSeat(passaggio, new PassengerRole(), Set.of(DayOfWeek.MONDAY));
    }

    @Test
    void ilTimerFaScadereLeRichiesteDopo48Ore() {
        TestClock orologio = new TestClock();
        BookingService bookingService = new BookingService(orologio);
        RequestExpiryTask timer = new RequestExpiryTask(bookingService);
        Booking richiesta = richiesta(bookingService);

        orologio.advance(Duration.ofHours(47));
        timer.expireOldRequests();
        assertEquals(BookingStatus.REQUESTED, richiesta.getStatus());

        orologio.advance(Duration.ofHours(1));
        timer.expireOldRequests();
        assertEquals(BookingStatus.EXPIRED, richiesta.getStatus());
    }

    @Test
    void lApplicazioneHaIlTimerAcceso() {
        assertTrue(scheduledTaskHolders.stream()
                .flatMap(holder -> holder.getScheduledTasks().stream())
                .anyMatch(task -> task.toString().contains("RequestExpiryTask.expireOldRequests")));
    }
}