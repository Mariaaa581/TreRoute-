package it.unibg.viavai.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import it.unibg.viavai.ride.CostSharingPricingStrategy;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.ride.ZoneDistance;
import it.unibg.viavai.ride.ZoneDistanceTable;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BookingServiceTest {

    /** Un orologio che si può far andare avanti, per provare la scadenza delle richieste. */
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

    /** Un osservatore che si ricorda i cambi di stato che gli arrivano. */
    private record Event(Booking booking, BookingStatus previous) {
    }

    private static class RecordingObserver implements BookingObserver {

        private final List<Event> events = new ArrayList<>();

        @Override
        public void onStatusChanged(Booking booking, BookingStatus previous) {
            events.add(new Event(booking, previous));
        }
    }

    private static final Set<DayOfWeek> MONDAY = Set.of(DayOfWeek.MONDAY);

    private final Zone seriate = new Zone("Seriate");
    private final Zone dalmine = new Zone("Dalmine");

    private TestClock clock;
    private BookingService service;
    private RecordingObserver observer;
    private DriverRole driver;
    private Vehicle car;
    private Ride ride;
    private PassengerRole anna;
    private PassengerRole luca;

    @BeforeEach
    void preparaServizioPassaggioEPasseggeri() {
        clock = new TestClock();
        service = new BookingService(clock);
        observer = new RecordingObserver();
        service.addObserver(observer);
        driver = new DriverRole();
        car = new Vehicle("Fiat Panda", "AB123CD", 5);
        driver.addVehicle(car);
        ride = passaggio(2);
        anna = new PassengerRole();
        luca = new PassengerRole();
    }

    @AfterEach
    void svuotaLaTabellaDelleDistanze() {
        ZoneDistanceTable.getInstance().load(List.of());
    }

    private Ride passaggio(int posti) {
        return new RideBuilder()
                .driver(driver)
                .vehicle(car)
                .route(seriate, dalmine)
                .schedule(LocalTime.of(7, 30), Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
                .offeredSeats(posti)
                .price(new BigDecimal("0.50"))
                .build();
    }

    // richiesta del posto (FUN.10)

    @Test
    void ogniPrenotazioneHaUnIdentificativoDiverso() {
        Booking prima = service.requestSeat(ride, anna, MONDAY);
        Booking seconda = service.requestSeat(ride, luca, MONDAY);

        assertNotNull(prima.getId());
        assertNotEquals(prima.getId(), seconda.getId());
    }

    @Test
    void richiedereUnPostoCreaUnaPrenotazioneInStatoRichiesta() {
        Booking booking = service.requestSeat(ride, anna, Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY));

        assertEquals(BookingStatus.REQUESTED, booking.getStatus());
        assertSame(ride, booking.getRide());
        assertSame(anna, booking.getPassenger());
        assertEquals(Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), booking.getDays());
        assertEquals(LocalDateTime.of(2026, 12, 14, 10, 0), booking.getRequestedAt());
    }

    @Test
    void laRichiestaNonTogliPostiLiberi() {
        service.requestSeat(ride, anna, MONDAY);

        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void piuPasseggeriPossonoRichiedereLoStessoPassaggio() {
        Ride unPosto = passaggio(1);

        service.requestSeat(unPosto, anna, MONDAY);
        service.requestSeat(unPosto, luca, MONDAY);

        assertEquals(2, service.getBookingsForRide(unPosto).size());
    }

    @Test
    void senzaPostiLiberiLaPrenotazioneNonVieneCreata() {
        ride.takeSeat();
        ride.takeSeat();

        assertThrows(IllegalStateException.class, () -> service.requestSeat(ride, anna, MONDAY));

        assertTrue(service.getBookingsForRide(ride).isEmpty());
        assertTrue(observer.events.isEmpty());
    }

    @Test
    void suUnPassaggioAnnullatoLaPrenotazioneNonVieneCreata() {
        ride.cancel();

        assertThrows(IllegalStateException.class, () -> service.requestSeat(ride, anna, MONDAY));

        assertTrue(service.getBookingsForRide(ride).isEmpty());
    }

    @Test
    void iGiorniDevonoEssereTraQuelliDelPassaggio() {
        assertThrows(IllegalArgumentException.class,
                () -> service.requestSeat(ride, anna, Set.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY)));

        assertTrue(service.getBookingsForRide(ride).isEmpty());
    }

    @Test
    void servonoPassaggioPasseggeroEAlmenoUnGiorno() {
        assertThrows(IllegalArgumentException.class, () -> service.requestSeat(null, anna, MONDAY));
        assertThrows(IllegalArgumentException.class, () -> service.requestSeat(ride, null, MONDAY));
        assertThrows(IllegalArgumentException.class, () -> service.requestSeat(ride, anna, null));
        assertThrows(IllegalArgumentException.class, () -> service.requestSeat(ride, anna, Set.of()));
    }

    @Test
    void ilPasseggeroNonPuoRichiedereDueVolteLoStessoPassaggio() {
        service.requestSeat(ride, anna, MONDAY);

        assertThrows(IllegalStateException.class,
                () -> service.requestSeat(ride, anna, Set.of(DayOfWeek.WEDNESDAY)));

        assertEquals(1, service.getBookingsForRide(ride).size());
    }

    @Test
    void dopoUnRifiutoIlPasseggeroPuoRichiedereDiNuovo() {
        Booking prima = service.requestSeat(ride, anna, MONDAY);
        service.reject(prima);

        Booking dopo = service.requestSeat(ride, anna, MONDAY);

        assertEquals(BookingStatus.REQUESTED, dopo.getStatus());
        assertEquals(2, service.getBookingsForRide(ride).size());
    }

    // risposta del conducente (FUN.11)

    @Test
    void accettareLaRichiestaLaConfermaETogliUnPosto() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);

        service.accept(booking);

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(1, ride.getFreeSeats());
    }

    @Test
    void seIPostiSonoFinitiAccettareLanciaUnErroreELaRichiestaResta() {
        Ride unPosto = passaggio(1);
        Booking prima = service.requestSeat(unPosto, anna, MONDAY);
        Booking seconda = service.requestSeat(unPosto, luca, MONDAY);
        service.accept(prima);
        int eventiPrima = observer.events.size();

        assertThrows(IllegalStateException.class, () -> service.accept(seconda));

        assertEquals(BookingStatus.REQUESTED, seconda.getStatus());
        assertEquals(0, unPosto.getFreeSeats());
        assertEquals(eventiPrima, observer.events.size());
    }

    @Test
    void nonSiAccettaDueVolteLaStessaRichiesta() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);
        service.accept(booking);

        assertThrows(IllegalStateException.class, () -> service.accept(booking));

        assertEquals(1, ride.getFreeSeats());
    }

    @Test
    void rifiutareLaRichiestaLaPortaInRifiutata() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);

        service.reject(booking);

        assertEquals(BookingStatus.REJECTED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void nonSiRifiutaUnaPrenotazioneGiaConfermata() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);
        service.accept(booking);

        assertThrows(IllegalStateException.class, () -> service.reject(booking));

        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    // annullamento da parte del passeggero (FUN.12)

    @Test
    void annullareUnaPrenotazioneConfermataLiberaIlPosto() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);
        service.accept(booking);

        service.cancel(booking);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void annullareUnaRichiestaNonCambiaIPosti() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);

        service.cancel(booking);

        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void nonSiAnnullaDueVolteLaStessaPrenotazione() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);
        service.accept(booking);
        service.cancel(booking);

        assertThrows(IllegalStateException.class, () -> service.cancel(booking));

        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void ilPostoLiberatoPuoEssereAccettatoPerUnAltroPasseggero() {
        Ride unPosto = passaggio(1);
        Booking prima = service.requestSeat(unPosto, anna, MONDAY);
        Booking seconda = service.requestSeat(unPosto, luca, MONDAY);
        service.accept(prima);
        service.cancel(prima);

        service.accept(seconda);

        assertEquals(BookingStatus.CONFIRMED, seconda.getStatus());
        assertEquals(0, unPosto.getFreeSeats());
    }

    // annullamento del passaggio da parte del conducente (FUN.14)

    @Test
    void annullareIlPassaggioAnnullaLePrenotazioniRichiesteEConfermate() {
        Booking confermata = service.requestSeat(ride, anna, MONDAY);
        service.accept(confermata);
        Booking richiesta = service.requestSeat(ride, luca, MONDAY);
        ride.cancel();

        service.cancelAllForRide(ride);

        assertEquals(BookingStatus.CANCELLED, confermata.getStatus());
        assertEquals(BookingStatus.CANCELLED, richiesta.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void annullareIlPassaggioNonToccaLeAltrePrenotazioni() {
        Booking rifiutata = service.requestSeat(ride, anna, MONDAY);
        service.reject(rifiutata);
        Ride altro = passaggio(2);
        Booking suAltroPassaggio = service.requestSeat(altro, luca, MONDAY);
        ride.cancel();

        service.cancelAllForRide(ride);

        assertEquals(BookingStatus.REJECTED, rifiutata.getStatus());
        assertEquals(BookingStatus.REQUESTED, suAltroPassaggio.getStatus());
    }

    @Test
    void perAnnullareLePrenotazioniIlPassaggioDeveEssereGiaAnnullato() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);

        assertThrows(IllegalStateException.class, () -> service.cancelAllForRide(ride));

        assertEquals(BookingStatus.REQUESTED, booking.getStatus());
    }

    @Test
    void annullareLePrenotazioniDiUnPassaggioNulloLanciaUnErrore() {
        assertThrows(IllegalArgumentException.class, () -> service.cancelAllForRide(null));
    }

    @Test
    void ilControllerAnnullaPrimaIlPassaggioEPoiLePrenotazioni() {
        ZoneDistanceTable table = ZoneDistanceTable.getInstance();
        table.load(List.of(new ZoneDistance(seriate, dalmine, new BigDecimal("14.0"))));
        RideService rideService = new RideService(new CostSharingPricingStrategy(), table);
        rideService.publishRide(ride);
        Booking booking = service.requestSeat(ride, anna, MONDAY);
        service.accept(booking);

        rideService.cancelRide(ride);
        service.cancelAllForRide(ride);

        assertEquals(RideStatus.CANCELLED, ride.getStatus());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    // scadenza delle richieste (FUN.15)

    @Test
    void unaRichiestaSenzaRispostaDopo48OreScade() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);
        clock.advance(Duration.ofHours(48));

        service.expireOldRequests();

        assertEquals(BookingStatus.EXPIRED, booking.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void unaRichiestaDiMenoDi48OreNonScade() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);
        clock.advance(Duration.ofHours(47).plusMinutes(59));

        service.expireOldRequests();

        assertEquals(BookingStatus.REQUESTED, booking.getStatus());
    }

    @Test
    void scadonoSoloLeRichiesteInAttesa() {
        Booking confermata = service.requestSeat(ride, anna, MONDAY);
        service.accept(confermata);
        Booking rifiutata = service.requestSeat(ride, luca, MONDAY);
        service.reject(rifiutata);
        clock.advance(Duration.ofHours(72));

        service.expireOldRequests();

        assertEquals(BookingStatus.CONFIRMED, confermata.getStatus());
        assertEquals(BookingStatus.REJECTED, rifiutata.getStatus());
    }

    @Test
    void laScadenzaVaDallaRichiestaDiOgniPrenotazione() {
        Booking vecchia = service.requestSeat(ride, anna, MONDAY);
        clock.advance(Duration.ofHours(30));
        Booking nuova = service.requestSeat(ride, luca, MONDAY);
        clock.advance(Duration.ofHours(30));

        service.expireOldRequests();

        assertEquals(BookingStatus.EXPIRED, vecchia.getStatus());
        assertEquals(BookingStatus.REQUESTED, nuova.getStatus());
    }

    @Test
    void unaRichiestaScadutaNonScadeDiNuovo() {
        service.requestSeat(ride, anna, MONDAY);
        clock.advance(Duration.ofHours(49));
        service.expireOldRequests();
        int eventi = observer.events.size();

        service.expireOldRequests();

        assertEquals(eventi, observer.events.size());
    }

    // osservatori (FUN.13)

    @Test
    void gliOsservatoriVengonoAvvisatiConLoStatoDiPrima() {
        Booking prima = service.requestSeat(ride, anna, MONDAY);
        service.accept(prima);
        service.cancel(prima);
        Booking seconda = service.requestSeat(ride, anna, MONDAY);
        service.reject(seconda);
        Booking terza = service.requestSeat(ride, anna, MONDAY);
        clock.advance(Duration.ofHours(48));
        service.expireOldRequests();

        assertEquals(List.of(
                new Event(prima, null),
                new Event(prima, BookingStatus.REQUESTED),
                new Event(prima, BookingStatus.CONFIRMED),
                new Event(seconda, null),
                new Event(seconda, BookingStatus.REQUESTED),
                new Event(terza, null),
                new Event(terza, BookingStatus.REQUESTED)), observer.events);
    }

    @Test
    void annullareIlPassaggioAvvisaGliOsservatoriPerOgniPrenotazione() {
        Booking confermata = service.requestSeat(ride, anna, MONDAY);
        service.accept(confermata);
        Booking richiesta = service.requestSeat(ride, luca, MONDAY);
        observer.events.clear();
        ride.cancel();

        service.cancelAllForRide(ride);

        assertEquals(List.of(
                new Event(confermata, BookingStatus.CONFIRMED),
                new Event(richiesta, BookingStatus.REQUESTED)), observer.events);
    }

    @Test
    void unaOperazioneFallitaNonAvvisaGliOsservatori() {
        Booking booking = service.requestSeat(ride, anna, MONDAY);
        service.reject(booking);
        int eventi = observer.events.size();

        assertThrows(IllegalStateException.class, () -> service.accept(booking));
        assertThrows(IllegalStateException.class, () -> service.cancel(booking));

        assertEquals(eventi, observer.events.size());
    }

    @Test
    void tuttiGliOsservatoriVengonoAvvisati() {
        RecordingObserver secondo = new RecordingObserver();
        service.addObserver(secondo);

        service.requestSeat(ride, anna, MONDAY);

        assertEquals(1, observer.events.size());
        assertEquals(1, secondo.events.size());
    }

    @Test
    void unOsservatoreRegistratoDueVolteVieneAvvisatoUnaVolta() {
        service.addObserver(observer);

        service.requestSeat(ride, anna, MONDAY);

        assertEquals(1, observer.events.size());
    }

    @Test
    void nonSiRegistraUnOsservatoreNullo() {
        assertThrows(IllegalArgumentException.class, () -> service.addObserver(null));
    }

    // controlli, elenchi e costruttori

    @Test
    void leOperazioniVoglionoUnaPrenotazioneCreataDalServizio() {
        Booking estranea = new Booking(ride, anna, MONDAY, LocalDateTime.of(2026, 12, 14, 10, 0));

        assertThrows(IllegalArgumentException.class, () -> service.accept(estranea));
        assertThrows(IllegalArgumentException.class, () -> service.reject(estranea));
        assertThrows(IllegalArgumentException.class, () -> service.cancel(estranea));
        assertThrows(IllegalArgumentException.class, () -> service.accept(null));
        assertThrows(IllegalArgumentException.class, () -> service.reject(null));
        assertThrows(IllegalArgumentException.class, () -> service.cancel(null));
        assertEquals(BookingStatus.REQUESTED, estranea.getStatus());
        assertEquals(2, ride.getFreeSeats());
    }

    @Test
    void trovaLePrenotazioniDiUnPassaggioEDiUnPasseggero() {
        Booking diAnna = service.requestSeat(ride, anna, MONDAY);
        Booking diLuca = service.requestSeat(ride, luca, MONDAY);
        Booking suAltroPassaggio = service.requestSeat(passaggio(2), anna, MONDAY);

        assertEquals(List.of(diAnna, diLuca), service.getBookingsForRide(ride));
        assertEquals(List.of(diAnna, suAltroPassaggio), service.getBookingsForPassenger(anna));
        assertEquals(List.of(diLuca), service.getBookingsForPassenger(luca));
        assertThrows(UnsupportedOperationException.class,
                () -> service.getBookingsForRide(ride).add(diAnna));
    }

    @Test
    void ilPasseggeroSenzaPrenotazioniHaUnElencoVuoto() {
        assertTrue(service.getBookingsForPassenger(anna).isEmpty());
        assertTrue(service.getBookingsForRide(ride).isEmpty());
    }

    @Test
    void gliElenchiVoglionoUnPassaggioEUnPasseggero() {
        assertThrows(IllegalArgumentException.class, () -> service.getBookingsForRide(null));
        assertThrows(IllegalArgumentException.class, () -> service.getBookingsForPassenger(null));
    }

    @Test
    void ilConducenteVedeSoloLePrenotazioniDeiSuoiPassaggi() {
        Ride altroSuo = passaggio(3);
        DriverRole altro = new DriverRole();
        Vehicle suaAuto = new Vehicle("Fiat Punto", "EF456GH", 5);
        altro.addVehicle(suaAuto);
        Ride diUnAltro = new RideBuilder()
                .driver(altro)
                .vehicle(suaAuto)
                .route(seriate, dalmine)
                .schedule(LocalTime.of(8, 0), MONDAY)
                .offeredSeats(2)
                .price(new BigDecimal("0.50"))
                .build();
        Booking prima = service.requestSeat(ride, anna, MONDAY);
        service.requestSeat(diUnAltro, anna, MONDAY);
        Booking seconda = service.requestSeat(altroSuo, luca, MONDAY);

        assertEquals(List.of(prima, seconda), service.getBookingsForDriver(driver));
        assertThrows(IllegalArgumentException.class, () -> service.getBookingsForDriver(null));
    }

    @Test
    void ilServizioSenzaArgomentiUsaLOrologioDelSistema() {
        LocalDateTime prima = LocalDateTime.now();

        Booking booking = new BookingService().requestSeat(ride, anna, MONDAY);

        assertFalse(booking.getRequestedAt().isBefore(prima));
        assertFalse(booking.getRequestedAt().isAfter(LocalDateTime.now()));
    }

    @Test
    void ilServizioVuoleUnOrologio() {
        assertThrows(IllegalArgumentException.class, () -> new BookingService(null));
    }
}