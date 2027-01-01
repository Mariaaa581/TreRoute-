package it.unibg.viavai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Prova come RideService salva i passaggi nel suo RideRepository. */
class RideStorageTest {

    /** Un repository in memoria che si ricorda i posti liberi a ogni salvataggio. */
    private static class RecordingRepository extends InMemoryRideRepository {

        private final List<Integer> savedFreeSeats = new ArrayList<>();

        @Override
        public void save(Ride ride) {
            super.save(ride);
            savedFreeSeats.add(ride.getFreeSeats());
        }
    }

    private final Zone seriate = new Zone("Seriate");
    private final Zone dalmine = new Zone("Dalmine");

    private ZoneDistanceTable table;
    private RecordingRepository repository;
    private RideService service;

    @BeforeEach
    void preparaServizioEDistanze() {
        table = ZoneDistanceTable.getInstance();
        table.load(List.of(new ZoneDistance(seriate, dalmine, new BigDecimal("14.0"))));
        repository = new RecordingRepository();
        service = new RideService(new CostSharingPricingStrategy(), table, repository);
    }

    @AfterEach
    void svuotaLaTabellaDelleDistanze() {
        table.load(List.of());
    }

    private Ride passaggio() {
        DriverRole driver = new DriverRole();
        Vehicle car = new Vehicle("Fiat Panda", "AB123CD", 5);
        driver.addVehicle(car);
        return new RideBuilder()
                .driver(driver)
                .vehicle(car)
                .route(seriate, dalmine)
                .schedule(LocalTime.of(7, 30), Set.of(DayOfWeek.MONDAY))
                .offeredSeats(3)
                .price(new BigDecimal("0.70"))
                .build();
    }

    @Test
    void ilPassaggioPubblicatoStaNelRepository() {
        Ride ride = service.publishRide(passaggio());

        assertSame(ride, repository.findById(ride.getId()).orElseThrow());
        assertEquals(List.of(ride), repository.findAll());
    }

    @Test
    void iPostiPresiELAnnullamentoVengonoSalvati() {
        Ride ride = service.publishRide(passaggio());

        ride.takeSeat();
        service.updateRide(ride);
        service.cancelRide(ride);

        assertEquals(List.of(3, 2, 2), repository.savedFreeSeats);
    }

    @Test
    void siAggiornaSoloUnPassaggioPubblicatoConQuestoServizio() {
        Ride nonPubblicato = passaggio();
        Ride diUnAltroServizio = new RideService(new CostSharingPricingStrategy(), table).publishRide(passaggio());
        service.publishRide(passaggio());

        assertThrows(IllegalArgumentException.class, () -> service.updateRide(null));
        assertThrows(IllegalArgumentException.class, () -> service.updateRide(nonPubblicato));
        assertThrows(IllegalArgumentException.class, () -> service.updateRide(diUnAltroServizio));
    }

    @Test
    void siRimettonoIPostiLiberiELoStatoSalvati() {
        Ride ride = passaggio();

        ride.restore(1, RideStatus.CANCELLED);

        assertEquals(1, ride.getFreeSeats());
        assertEquals(RideStatus.CANCELLED, ride.getStatus());
    }

    @Test
    void nonSiRimettonoDatiSbagliati() {
        Ride ride = passaggio();

        assertThrows(IllegalArgumentException.class, () -> ride.restore(-1, RideStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () -> ride.restore(4, RideStatus.ACTIVE));
        assertThrows(IllegalArgumentException.class, () -> ride.restore(3, null));
    }

    @Test
    void ilServizioVuoleUnRepository() {
        assertThrows(IllegalArgumentException.class, () -> new RideService((RideRepository) null));
    }
}