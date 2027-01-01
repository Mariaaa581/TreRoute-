package it.unibg.viavai.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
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
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {

    /** Un orologio che si può far andare avanti, per provare l'ordine delle notifiche. */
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

    private static final Set<DayOfWeek> MONDAY_AND_WEDNESDAY = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

    /** Il passaggio e i giorni prenotati come compaiono nei testi delle notifiche. */
    private static final String RIDE = "Seriate-Dalmine alle 07:30 (lunedì, mercoledì)";

    /** Lo stesso passaggio come compare nei testi in inglese. */
    private static final String ENGLISH_RIDE = "Seriate-Dalmine at 07:30 (Monday, Wednesday)";

    private TestClock clock;
    private BookingService bookings;
    private NotificationService notifications;
    private User marco;
    private User anna;
    private User luca;
    private Ride ride;

    @BeforeEach
    void preparaServiziUtentiEPassaggio() {
        clock = new TestClock();
        bookings = new BookingService(clock);
        notifications = new NotificationService(clock);
        bookings.addObserver(notifications);
        marco = utente("Marco", new DriverRole());
        anna = utente("Anna", new PassengerRole());
        luca = utente("Luca", new PassengerRole());
        DriverRole driver = (DriverRole) marco.getRole();
        Vehicle car = new Vehicle("Fiat Panda", "AB123CD", 5);
        driver.addVehicle(car);
        ride = new RideBuilder()
                .driver(driver)
                .vehicle(car)
                .route(new Zone("Seriate"), new Zone("Dalmine"))
                .schedule(LocalTime.of(7, 30), EnumSet.allOf(DayOfWeek.class))
                .offeredSeats(2)
                .price(new BigDecimal("0.50"))
                .build();
    }

    private User utente(String nome, Role ruolo) {
        User user = new User(nome, "Rossi", nome.toLowerCase() + "@example.com", "segreta");
        user.setRole(ruolo);
        return user;
    }

    private Booking richiesta(User passeggero) {
        return bookings.requestSeat(ride, (PassengerRole) passeggero.getRole(), MONDAY_AND_WEDNESDAY);
    }

    private String ultimoTesto(User user) {
        return notifications.getNotifications(user).get(0).getText();
    }

    // un testo per ogni cambio di stato (FUN.13)

    @Test
    void unaNuovaRichiestaAvvisaPasseggeroEConducente() {
        richiesta(anna);

        assertEquals("Hai chiesto un posto sul passaggio " + RIDE + ". Il conducente deve ancora rispondere.",
                ultimoTesto(anna));
        assertEquals("Hai ricevuto una richiesta di prenotazione per il passaggio " + RIDE + ".",
                ultimoTesto(marco));
    }

    @Test
    void accettareLaRichiestaAvvisaPasseggeroEConducente() {
        bookings.accept(richiesta(anna));

        assertEquals("Il conducente ha accettato la tua richiesta per il passaggio " + RIDE + ".",
                ultimoTesto(anna));
        assertEquals("Hai accettato una richiesta per il passaggio " + RIDE + ".", ultimoTesto(marco));
    }

    @Test
    void rifiutareLaRichiestaAvvisaPasseggeroEConducente() {
        bookings.reject(richiesta(anna));

        assertEquals("Il conducente ha rifiutato la tua richiesta per il passaggio " + RIDE + ".",
                ultimoTesto(anna));
        assertEquals("Hai rifiutato una richiesta per il passaggio " + RIDE + ".", ultimoTesto(marco));
    }

    @Test
    void seIlPasseggeroAnnullaLaPrenotazioneAvvisaPasseggeroEConducente() {
        bookings.cancel(richiesta(anna));

        assertEquals("Hai annullato la tua prenotazione per il passaggio " + RIDE + ".", ultimoTesto(anna));
        assertEquals("Un passeggero ha annullato la prenotazione per il passaggio " + RIDE + ".",
                ultimoTesto(marco));
    }

    @Test
    void seIlConducenteAnnullaIlPassaggioAvvisaIPasseggeriEIlConducente() {
        bookings.accept(richiesta(anna));
        richiesta(luca);
        ride.cancel();

        bookings.cancelAllForRide(ride);

        assertEquals("Il conducente ha annullato il passaggio " + RIDE + ": la tua prenotazione è annullata.",
                ultimoTesto(anna));
        assertEquals("Il conducente ha annullato il passaggio " + RIDE + ": la tua prenotazione è annullata.",
                ultimoTesto(luca));
        assertEquals("Hai annullato il passaggio " + RIDE + ": la prenotazione collegata è annullata.",
                ultimoTesto(marco));
    }

    @Test
    void quandoLaRichiestaScadeAvvisaPasseggeroEConducente() {
        richiesta(anna);
        clock.advance(Duration.ofHours(48));

        bookings.expireOldRequests();

        assertEquals("La tua richiesta per il passaggio " + RIDE
                + " è scaduta: il conducente non ha risposto entro 48 ore.", ultimoTesto(anna));
        assertEquals("Una richiesta per il passaggio " + RIDE + " è scaduta: non hai risposto entro 48 ore.",
                ultimoTesto(marco));
    }

    @Test
    void ilTestoDiceTuttiIGiorniPrenotatiDaLunediADomenica() {
        bookings.requestSeat(ride, (PassengerRole) anna.getRole(), EnumSet.allOf(DayOfWeek.class));

        assertEquals("Hai chiesto un posto sul passaggio Seriate-Dalmine alle 07:30 (lunedì, martedì, mercoledì, "
                + "giovedì, venerdì, sabato, domenica). Il conducente deve ancora rispondere.", ultimoTesto(anna));
    }

    // gli stessi testi in inglese (GUI.1)

    private String ultimoTestoInInglese(User user) {
        return notifications.getNotifications(user).get(0).getText(Locale.ENGLISH);
    }

    @Test
    void unaNuovaRichiestaHaIlTestoInInglese() {
        richiesta(anna);

        assertEquals("You asked for a seat on the ride " + ENGLISH_RIDE + ". The driver has not answered yet.",
                ultimoTestoInInglese(anna));
        assertEquals("You received a booking request for the ride " + ENGLISH_RIDE + ".",
                ultimoTestoInInglese(marco));
    }

    @Test
    void accettareERifiutareHannoIlTestoInInglese() {
        bookings.accept(richiesta(anna));
        bookings.reject(richiesta(luca));

        assertEquals("The driver accepted your request for the ride " + ENGLISH_RIDE + ".",
                ultimoTestoInInglese(anna));
        assertEquals("The driver rejected your request for the ride " + ENGLISH_RIDE + ".",
                ultimoTestoInInglese(luca));
        assertEquals("You rejected a request for the ride " + ENGLISH_RIDE + ".", ultimoTestoInInglese(marco));
    }

    @Test
    void annullareLaPrenotazioneHaIlTestoInInglese() {
        bookings.cancel(richiesta(anna));

        assertEquals("You cancelled your booking for the ride " + ENGLISH_RIDE + ".", ultimoTestoInInglese(anna));
        assertEquals("A passenger cancelled the booking for the ride " + ENGLISH_RIDE + ".",
                ultimoTestoInInglese(marco));
    }

    @Test
    void annullareIlPassaggioHaIlTestoInInglese() {
        bookings.accept(richiesta(anna));
        ride.cancel();

        bookings.cancelAllForRide(ride);

        assertEquals("The driver cancelled the ride " + ENGLISH_RIDE + ": your booking is cancelled.",
                ultimoTestoInInglese(anna));
        assertEquals("You cancelled the ride " + ENGLISH_RIDE + ": the linked booking is cancelled.",
                ultimoTestoInInglese(marco));
    }

    @Test
    void laScadenzaHaIlTestoInInglese() {
        richiesta(anna);
        clock.advance(Duration.ofHours(48));

        bookings.expireOldRequests();

        assertEquals("Your request for the ride " + ENGLISH_RIDE
                + " has expired: the driver did not answer within 48 hours.", ultimoTestoInInglese(anna));
        assertEquals("A request for the ride " + ENGLISH_RIDE + " has expired: you did not answer within 48 hours.",
                ultimoTestoInInglese(marco));
    }

    // chi vede cosa (FUN.13 e GUI.11)

    @Test
    void ogniUtenteVedeSoloLeSueNotifiche() {
        richiesta(anna);

        assertEquals(1, notifications.getNotifications(anna).size());
        assertEquals(1, notifications.getNotifications(marco).size());
        assertTrue(notifications.getNotifications(luca).isEmpty());
    }

    @Test
    void ogniPasseggeroVedeLeNotificheDellaPropriaPrenotazioneEIlConducenteLeVedeTutte() {
        richiesta(anna);
        bookings.reject(richiesta(luca));

        assertEquals(1, notifications.getNotifications(anna).size());
        assertEquals(2, notifications.getNotifications(luca).size());
        assertEquals(3, notifications.getNotifications(marco).size());
    }

    @Test
    void leNotificheSonoDallaPiuRecenteAllaMenoRecente() {
        Booking booking = richiesta(anna);
        clock.advance(Duration.ofHours(1));
        bookings.accept(booking);
        clock.advance(Duration.ofHours(1));
        bookings.cancel(booking);

        List<Notification> perAnna = notifications.getNotifications(anna);

        assertEquals(3, perAnna.size());
        assertTrue(perAnna.get(0).getText().startsWith("Hai annullato"));
        assertTrue(perAnna.get(1).getText().startsWith("Il conducente ha accettato"));
        assertTrue(perAnna.get(2).getText().startsWith("Hai chiesto un posto"));
        assertTrue(perAnna.get(0).getCreatedAt().isAfter(perAnna.get(1).getCreatedAt()));
        assertTrue(perAnna.get(1).getCreatedAt().isAfter(perAnna.get(2).getCreatedAt()));
    }

    @Test
    void laNotificaHaDestinatarioEMomentoDelCambioDiStato() {
        clock.advance(Duration.ofMinutes(5));

        richiesta(anna);

        Notification notificaDiAnna = notifications.getNotifications(anna).get(0);
        assertSame(anna.getRole(), notificaDiAnna.getRecipient());
        assertEquals(LocalDateTime.of(2026, 12, 14, 10, 5), notificaDiAnna.getCreatedAt());
        assertSame(marco.getRole(), notifications.getNotifications(marco).get(0).getRecipient());
    }

    @Test
    void unaOperazioneFallitaNonCreaNotifiche() {
        Booking booking = richiesta(anna);
        bookings.reject(booking);
        int notificheDiAnna = notifications.getNotifications(anna).size();

        assertThrows(IllegalStateException.class, () -> bookings.accept(booking));

        assertEquals(notificheDiAnna, notifications.getNotifications(anna).size());
    }

    @Test
    void unUtenteSenzaRuoloNonHaNotifiche() {
        richiesta(anna);

        assertTrue(notifications.getNotifications(new User("Sara", "Verdi", "sara@example.com", "segreta"))
                .isEmpty());
    }

    @Test
    void lElencoDelleNotificheNonSiModifica() {
        richiesta(anna);

        List<Notification> perAnna = notifications.getNotifications(anna);

        assertThrows(UnsupportedOperationException.class, () -> perAnna.clear());
    }

    // dati sbagliati e costruttori

    @Test
    void getNotificationsVuoleUnUtente() {
        assertThrows(IllegalArgumentException.class, () -> notifications.getNotifications(null));
    }

    @Test
    void onStatusChangedVuoleUnaPrenotazione() {
        assertThrows(IllegalArgumentException.class, () -> notifications.onStatusChanged(null, null));
    }

    @Test
    void ilServizioSenzaArgomentiUsaLOrologioDelSistema() {
        NotificationService conOrologioDelSistema = new NotificationService();
        Booking booking = richiesta(anna);

        conOrologioDelSistema.onStatusChanged(booking, null);

        Notification notifica = conOrologioDelSistema.getNotifications(anna).get(0);
        assertNotNull(notifica.getCreatedAt());
        assertFalse(notifica.getCreatedAt().isAfter(LocalDateTime.now()));
    }

    @Test
    void ilServizioVuoleUnOrologio() {
        assertThrows(IllegalArgumentException.class, () -> new NotificationService(null));
    }
}