package it.unibg.viavai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RideBuilderTest {

    private final Zone seriate = new Zone("Seriate");
    private final Zone dalmine = new Zone("Dalmine");

    private DriverRole driver;
    private Vehicle car;

    @BeforeEach
    void preparaIlConducenteConUnaAutoDaCinquePosti() {
        driver = new DriverRole();
        car = new Vehicle("Fiat Panda", "AB123CD", 5);
        driver.addVehicle(car);
    }

    private RideBuilder builderCompleto() {
        return new RideBuilder()
                .driver(driver)
                .vehicle(car)
                .route(seriate, dalmine)
                .schedule(LocalTime.of(7, 30), Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
                .offeredSeats(3)
                .price(new BigDecimal("0.70"));
    }

    @Test
    void creaUnPassaggioConTuttiIDatiObbligatori() {
        Ride ride = builderCompleto().build();

        assertSame(driver, ride.getDriver());
        assertSame(car, ride.getVehicle());
        assertSame(seriate, ride.getDepartureZone());
        assertSame(dalmine, ride.getArrivalZone());
        assertEquals(LocalTime.of(7, 30), ride.getDepartureTime());
        assertEquals(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), ride.getWeekDays());
        assertEquals(3, ride.getOfferedSeats());
        assertEquals(new BigDecimal("0.70"), ride.getPrice());
    }

    @Test
    void ilNuovoPassaggioEAttivoEHaTuttiIPostiLiberi() {
        Ride ride = builderCompleto().build();

        assertEquals(RideStatus.ACTIVE, ride.getStatus());
        assertEquals(3, ride.getFreeSeats());
        assertNull(ride.getId());
    }

    @Test
    void iDatiFacoltativiSonoVuotiSeNonSiIndicano() {
        Ride ride = builderCompleto().build();

        assertNull(ride.getMeetingPoint());
        assertNull(ride.getNotes());
        assertNull(ride.getTolls());
        assertNull(ride.getLuggage());
    }

    @Test
    void iDatiFacoltativiSiSalvano() {
        Ride ride = builderCompleto()
                .meetingPoint("Davanti alla stazione")
                .notes("Parto puntuale")
                .tolls("Nessuno")
                .luggage("Solo zaini")
                .build();

        assertEquals("Davanti alla stazione", ride.getMeetingPoint());
        assertEquals("Parto puntuale", ride.getNotes());
        assertEquals("Nessuno", ride.getTolls());
        assertEquals("Solo zaini", ride.getLuggage());
    }

    @Test
    void iGiorniDellaSettimanaSiCopianoENonSiPossonoCambiare() {
        Set<DayOfWeek> giorni = new HashSet<>(Set.of(DayOfWeek.MONDAY));
        Ride ride = builderCompleto().schedule(LocalTime.of(7, 30), giorni).build();

        giorni.add(DayOfWeek.FRIDAY);

        assertEquals(Set.of(DayOfWeek.MONDAY), ride.getWeekDays());
        assertThrows(UnsupportedOperationException.class, () -> ride.getWeekDays().add(DayOfWeek.FRIDAY));
    }

    @Test
    void senzaConducenteOVeicoloLanciaUnErrore() {
        assertThrows(IllegalArgumentException.class, () -> builderCompleto().driver(null).build());
        assertThrows(IllegalArgumentException.class, () -> builderCompleto().vehicle(null).build());
    }

    @Test
    void senzaLeDueZoneLanciaUnErrore() {
        assertThrows(IllegalArgumentException.class, () -> builderCompleto().route(null, dalmine).build());
        assertThrows(IllegalArgumentException.class, () -> builderCompleto().route(seriate, null).build());
    }

    @Test
    void senzaOrarioOSenzaGiorniLanciaUnErrore() {
        Set<DayOfWeek> lunedi = Set.of(DayOfWeek.MONDAY);

        assertThrows(IllegalArgumentException.class, () -> builderCompleto().schedule(null, lunedi).build());
        assertThrows(IllegalArgumentException.class,
                () -> builderCompleto().schedule(LocalTime.of(7, 30), null).build());
        assertThrows(IllegalArgumentException.class,
                () -> builderCompleto().schedule(LocalTime.of(7, 30), Set.of()).build());
    }

    @Test
    void senzaPrezzoLanciaUnErrore() {
        assertThrows(IllegalArgumentException.class, () -> builderCompleto().price(null).build());
    }

    @Test
    void ilPrezzoNonPuoEssereNegativoMaZeroVa() {
        assertThrows(IllegalArgumentException.class,
                () -> builderCompleto().price(new BigDecimal("-0.01")).build());
        assertEquals(0, builderCompleto().price(BigDecimal.ZERO).build().getPrice().signum());
    }

    @Test
    void ilVeicoloDeveEssereUnoDiQuelliDelConducente() {
        Vehicle dellAltro = new Vehicle("Fiat 500", "ZZ999ZZ", 4);

        assertThrows(IllegalArgumentException.class, () -> builderCompleto().vehicle(dellAltro).build());
    }

    @Test
    void iPostiOffertiSonoAlmenoUno() {
        assertThrows(IllegalArgumentException.class, () -> builderCompleto().offeredSeats(0).build());
        assertEquals(1, builderCompleto().offeredSeats(1).build().getOfferedSeats());
    }

    @Test
    void iPostiOffertiNonSuperanoIPostiDelVeicoloMenoUno() {
        // auto da 5 posti: al massimo 4 (requisito FUN.8)
        assertEquals(4, builderCompleto().offeredSeats(4).build().getOfferedSeats());
        assertThrows(IllegalArgumentException.class, () -> builderCompleto().offeredSeats(5).build());
    }

    @Test
    void conUnaAutoDaDuePostiSiOffreUnPostoSolo() {
        Vehicle piccola = new Vehicle("Smart", "SM001RT", 2);
        driver.addVehicle(piccola);

        assertEquals(1, builderCompleto().vehicle(piccola).offeredSeats(1).build().getOfferedSeats());
        assertThrows(IllegalArgumentException.class,
                () -> builderCompleto().vehicle(piccola).offeredSeats(2).build());
    }
}