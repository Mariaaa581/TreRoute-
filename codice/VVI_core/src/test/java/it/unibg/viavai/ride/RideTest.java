package it.unibg.viavai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RideTest {

    private Ride ride;

    @BeforeEach
    void creaUnPassaggioConDuePostiOfferti() {
        DriverRole driver = new DriverRole();
        Vehicle car = new Vehicle("Fiat Panda", "AB123CD", 5);
        driver.addVehicle(car);
        ride = new RideBuilder()
                .driver(driver)
                .vehicle(car)
                .route(new Zone("Seriate"), new Zone("Dalmine"))
                .schedule(LocalTime.of(7, 30), Set.of(DayOfWeek.MONDAY))
                .offeredSeats(2)
                .price(new BigDecimal("0.50"))
                .build();
    }

    @Test
    void prendereUnPostoDiminuisceIPostiLiberi() {
        ride.takeSeat();

        assertEquals(1, ride.getFreeSeats());
        assertEquals(2, ride.getOfferedSeats());
    }

    @Test
    void senzaPostiLiberiNonSiPuoPrendereUnPosto() {
        ride.takeSeat();
        ride.takeSeat();

        assertEquals(0, ride.getFreeSeats());
        assertThrows(IllegalStateException.class, () -> ride.takeSeat());
        assertEquals(0, ride.getFreeSeats());
    }

    @Test
    void liberareUnPostoAumentaIPostiLiberi() {
        ride.takeSeat();

        ride.releaseSeat();

        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void seTuttiIPostiSonoLiberiNonSiPuoLiberareUnAltroPosto() {
        assertThrows(IllegalStateException.class, () -> ride.releaseSeat());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void annullareIlPassaggioLoPortaNelloStatoAnnullato() {
        ride.cancel();

        assertEquals(RideStatus.CANCELLED, ride.getStatus());
    }

    @Test
    void annullareDueVolteIlPassaggioNonDaErrori() {
        ride.cancel();
        ride.cancel();

        assertEquals(RideStatus.CANCELLED, ride.getStatus());
    }

    @Test
    void suUnPassaggioAnnullatoNonSiPrendonoPosti() {
        ride.cancel();

        assertThrows(IllegalStateException.class, () -> ride.takeSeat());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void suUnPassaggioAnnullatoSiPossonoLiberarePosti() {
        ride.takeSeat();
        ride.cancel();

        ride.releaseSeat();

        assertEquals(2, ride.getFreeSeats());
    }
}