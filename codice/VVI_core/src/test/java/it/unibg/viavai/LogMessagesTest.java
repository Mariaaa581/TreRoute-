package it.unibg.viavai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.NotificationService;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.ride.ZoneDistance;
import it.unibg.viavai.ride.ZoneDistanceTable;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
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
import java.util.concurrent.CopyOnWriteArrayList;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.AbstractAppender;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.config.Property;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Controlla i messaggi di log dei servizi (requisito NFR.8): le operazioni importanti scrivono un messaggio
 * con il livello giusto, e nei messaggi non finiscono mai l'email o la password degli utenti.
 */
class LogMessagesTest {

    /** Il nome che hanno in comune i package di tutti i nostri servizi. */
    private static final String NOSTRI_MESSAGGI = "it.unibg.viavai";

    /** Un registro finto: si ricorda i messaggi che riceve, invece di scriverli. */
    private static class RegistroFinto extends AbstractAppender {

        private final List<LogEvent> eventi = new CopyOnWriteArrayList<>();

        RegistroFinto() {
            super("RegistroFinto", null, null, true, Property.EMPTY_ARRAY);
        }

        @Override
        public void append(LogEvent evento) {
            eventi.add(evento.toImmutable());
        }

        boolean contiene(Level livello, String frammento) {
            return eventi.stream().anyMatch(evento -> evento.getLevel() == livello
                    && evento.getMessage().getFormattedMessage().contains(frammento));
        }

        boolean contieneTesto(String frammento) {
            return eventi.stream().anyMatch(evento -> evento.getMessage().getFormattedMessage().contains(frammento));
        }
    }

    /** Un orologio che si può far andare avanti, per provare la scadenza delle richieste. */
    private static class OrologioCheAvanza extends Clock {

        private Instant istante = Instant.parse("2026-12-14T10:00:00Z");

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
            return istante;
        }

        void avanza(Duration durata) {
            istante = istante.plus(durata);
        }
    }

    private final Zone seriate = new Zone("Seriate");
    private final Zone dalmine = new Zone("Dalmine");

    private LoggerContext contesto;
    private RegistroFinto registro;
    private OrologioCheAvanza orologio;
    private BookingService prenotazioni;
    private DriverRole conducente;
    private Vehicle auto;

    @BeforeEach
    void ascoltaIMessaggiEPreparaIlConducente() {
        contesto = (LoggerContext) LogManager.getContext(false);
        registro = new RegistroFinto();
        registro.start();
        LoggerConfig ascolto = new LoggerConfig(NOSTRI_MESSAGGI, Level.DEBUG, false);
        ascolto.addAppender(registro, null, null);
        contesto.getConfiguration().addLogger(NOSTRI_MESSAGGI, ascolto);
        contesto.updateLoggers();

        ZoneDistanceTable.getInstance().load(List.of(new ZoneDistance(seriate, dalmine, new BigDecimal("14.0"))));
        orologio = new OrologioCheAvanza();
        prenotazioni = new BookingService(orologio);
        conducente = new DriverRole();
        auto = new Vehicle("Fiat Panda", "AB123CD", 5);
        conducente.addVehicle(auto);
    }

    @AfterEach
    void smettiDiAscoltareESvuotaLaTabellaDelleDistanze() {
        contesto.getConfiguration().removeLogger(NOSTRI_MESSAGGI);
        contesto.updateLoggers();
        registro.stop();
        ZoneDistanceTable.getInstance().load(List.of());
    }

    private Ride passaggio(int posti, String prezzo) {
        return new RideBuilder()
                .driver(conducente)
                .vehicle(auto)
                .route(seriate, dalmine)
                .schedule(LocalTime.of(7, 30), Set.of(DayOfWeek.MONDAY))
                .offeredSeats(posti)
                .price(new BigDecimal(prezzo))
                .build();
    }

    // utenti (FUN.1 e FUN.4)

    @Test
    void registrareUnUtenteScriveUnMessaggioSenzaEmailNePassword() {
        new UserService().register(new User("Anna", "Bianchi", "anna@example.com", "segreta123"),
                new PassengerRole());

        assertTrue(registro.contiene(Level.INFO, "Registrato un nuovo utente con il ruolo passeggero"));
        assertFalse(registro.contieneTesto("anna@example.com"));
        assertFalse(registro.contieneTesto("segreta123"));
    }

    @Test
    void unaEmailGiaUsataScriveUnAvviso() {
        UserService utenti = new UserService();
        utenti.register(new User("Anna", "Bianchi", "anna@example.com", "x"), new PassengerRole());

        assertThrows(IllegalArgumentException.class,
                () -> utenti.register(new User("Anna", "Rossi", "ANNA@example.com", "y"), new DriverRole()));

        assertTrue(registro.contiene(Level.WARN, "l'email è già usata"));
    }

    @Test
    void aggiungereUnVeicoloScriveUnMessaggioInformativo() {
        new UserService().addVehicle(new DriverRole(), new Vehicle("Fiat Panda", "AB123CD", 5));

        assertTrue(registro.contiene(Level.INFO, "Aggiunto un veicolo a un conducente (posti: 5)"));
    }

    // passaggi (FUN.5, FUN.7, FUN.9 e FUN.14)

    @Test
    void pubblicareUnPassaggioScriveUnMessaggioInformativo() {
        new RideService().publishRide(passaggio(3, "0.70"));

        assertTrue(registro.contiene(Level.INFO,
                "Pubblicato un passaggio Seriate-Dalmine (posti: 3, prezzo: 0.70 €)"));
    }

    @Test
    void unPrezzoTroppoAltoScriveUnAvviso() {
        RideService passaggi = new RideService();

        assertThrows(IllegalArgumentException.class, () -> passaggi.publishRide(passaggio(3, "0.71")));

        assertTrue(registro.contiene(Level.WARN, "il prezzo di 0.71 € supera il massimo consentito di 0.70 €"));
    }

    @Test
    void laRicercaScriveMessaggiDiDebug() {
        RideService passaggi = new RideService();

        passaggi.search(seriate, dalmine, DayOfWeek.MONDAY, LocalTime.of(7, 0));
        passaggi.publishRide(passaggio(3, "0.70"));
        passaggi.search(seriate, dalmine, DayOfWeek.MONDAY, LocalTime.of(7, 0));

        assertTrue(registro.contiene(Level.DEBUG, "Ricerca Seriate-Dalmine: nessun passaggio trovato"));
        assertTrue(registro.contiene(Level.DEBUG, "Ricerca Seriate-Dalmine: passaggi trovati: 1"));
    }

    @Test
    void annullareUnPassaggioScriveUnMessaggioInformativo() {
        RideService passaggi = new RideService();
        Ride ride = passaggi.publishRide(passaggio(3, "0.70"));

        passaggi.cancelRide(ride);

        assertTrue(registro.contiene(Level.INFO, "Annullato il passaggio Seriate-Dalmine"));
    }

    // prenotazioni (FUN.10, FUN.11, FUN.12, FUN.14 e FUN.15)

    @Test
    void ogniPassoDellaPrenotazioneScriveUnMessaggio() {
        Ride ride = passaggio(3, "0.50");
        PassengerRole anna = new PassengerRole();

        Booking richiesta = prenotazioni.requestSeat(ride, anna, Set.of(DayOfWeek.MONDAY));
        assertTrue(registro.contiene(Level.INFO,
                "Richiesta di un posto sul passaggio Seriate-Dalmine (giorni scelti: 1)"));

        prenotazioni.accept(richiesta);
        assertTrue(registro.contiene(Level.INFO,
                "Richiesta accettata sul passaggio Seriate-Dalmine (posti liberi: 2)"));

        prenotazioni.cancel(richiesta);
        assertTrue(registro.contiene(Level.INFO,
                "Prenotazione annullata sul passaggio Seriate-Dalmine (stato di prima: CONFIRMED)"));
    }

    @Test
    void ilRifiutoDelConducenteScriveUnMessaggio() {
        Booking richiesta = prenotazioni.requestSeat(passaggio(3, "0.50"), new PassengerRole(),
                Set.of(DayOfWeek.MONDAY));

        prenotazioni.reject(richiesta);

        assertTrue(registro.contiene(Level.INFO, "Richiesta rifiutata dal conducente sul passaggio Seriate-Dalmine"));
    }

    @Test
    void senzaPostiLiberiLaRichiestaScriveUnAvviso() {
        Ride ride = passaggio(1, "0.50");
        prenotazioni.accept(prenotazioni.requestSeat(ride, new PassengerRole(), Set.of(DayOfWeek.MONDAY)));

        assertThrows(IllegalStateException.class,
                () -> prenotazioni.requestSeat(ride, new PassengerRole(), Set.of(DayOfWeek.MONDAY)));

        assertTrue(registro.contiene(Level.WARN, "il passaggio Seriate-Dalmine non ha posti liberi"));
    }

    @Test
    void unPassaggioAnnullatoScriveUnAvvisoAllaRichiesta() {
        Ride ride = passaggio(3, "0.50");
        ride.cancel();

        assertThrows(IllegalStateException.class,
                () -> prenotazioni.requestSeat(ride, new PassengerRole(), Set.of(DayOfWeek.MONDAY)));

        assertTrue(registro.contiene(Level.WARN, "il passaggio Seriate-Dalmine è annullato"));
    }

    @Test
    void unaSecondaRichiestaDelloStessoPasseggeroScriveUnAvviso() {
        Ride ride = passaggio(3, "0.50");
        PassengerRole anna = new PassengerRole();
        prenotazioni.requestSeat(ride, anna, Set.of(DayOfWeek.MONDAY));

        assertThrows(IllegalStateException.class,
                () -> prenotazioni.requestSeat(ride, anna, Set.of(DayOfWeek.MONDAY)));

        assertTrue(registro.contiene(Level.WARN, "ha già una prenotazione sul passaggio Seriate-Dalmine"));
    }

    @Test
    void annullareIlPassaggioScriveQuantePrenotazioniSonoStateAnnullate() {
        RideService passaggi = new RideService();
        Ride ride = passaggi.publishRide(passaggio(3, "0.70"));
        prenotazioni.accept(prenotazioni.requestSeat(ride, new PassengerRole(), Set.of(DayOfWeek.MONDAY)));

        passaggi.cancelRide(ride);
        prenotazioni.cancelAllForRide(ride);

        assertTrue(registro.contiene(Level.INFO, "Prenotazioni annullate per il passaggio Seriate-Dalmine: 1"));
    }

    @Test
    void laScadenzaScriveQuanteRichiesteSonoScadute() {
        prenotazioni.requestSeat(passaggio(3, "0.50"), new PassengerRole(), Set.of(DayOfWeek.MONDAY));

        prenotazioni.expireOldRequests();
        orologio.avanza(Duration.ofHours(48));
        prenotazioni.expireOldRequests();

        assertTrue(registro.contiene(Level.DEBUG, "Nessuna richiesta da far scadere"));
        assertTrue(registro.contiene(Level.INFO, "Richieste scadute perché senza risposta da 48 ore: 1"));
    }

    @Test
    void ogniCambioDiStatoScriveMessaggiDiDebugDegliOsservatoriEDelleNotifiche() {
        prenotazioni.addObserver(new NotificationService());

        prenotazioni.requestSeat(passaggio(3, "0.50"), new PassengerRole(), Set.of(DayOfWeek.MONDAY));

        assertTrue(registro.contiene(Level.DEBUG,
                "Avviso gli osservatori (1): la prenotazione passa da null a REQUESTED"));
        assertTrue(registro.contiene(Level.DEBUG, "Create due notifiche, per il passeggero e per il conducente"));
    }
}