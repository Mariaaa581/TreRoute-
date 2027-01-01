package it.unibg.viavai.booking;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Servizio delle notifiche: è un {@link BookingObserver}, quindi a ogni cambio di stato di una prenotazione
 * crea una notifica per il conducente e una per il passeggero (requisito FUN.13), anche quando la richiesta
 * scade (FUN.15) o il conducente annulla il passaggio (FUN.14). Ogni utente vede solo le sue notifiche,
 * dalla più recente alla meno recente (GUI.11). Ogni testo è scritto in italiano e in inglese (GUI.1).
 * Per ora le notifiche restano in memoria.
 * Quando arriverà il database, cambierà solo il modo di salvarle.
 */
public class NotificationService implements BookingObserver {

    /** Il registro dei messaggi di log di questo servizio (NFR.8). */
    private static final Logger LOG = LogManager.getLogger(NotificationService.class);

    /** Il modo di scrivere l'orario nel testo, per esempio 07:30. */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    /** I giorni della settimana come si scrivono nel testo, da lunedì a domenica. */
    private static final String[] DAY_NAMES =
            {"lunedì", "martedì", "mercoledì", "giovedì", "venerdì", "sabato", "domenica"};

    /** L'orologio che dà il momento delle notifiche: nei test si può sostituire. */
    private final Clock clock;

    /** Le notifiche create, in ordine di creazione. */
    private final List<Notification> notifications = new CopyOnWriteArrayList<>();

    /**
     * Crea il servizio con l'orologio del sistema.
     */
    public NotificationService() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Crea il servizio con un orologio a scelta, per esempio uno fermo nei test.
     *
     * @param clock l'orologio che dà il momento delle notifiche
     * @throws IllegalArgumentException se l'orologio manca
     */
    public NotificationService(Clock clock) {
        if (clock == null) {
            throw new IllegalArgumentException("Serve l'orologio");
        }
        this.clock = clock;
    }

    /**
     * Crea una notifica per il passeggero e una per il conducente della prenotazione (requisito FUN.13).
     * Il testo dipende dal nuovo stato della prenotazione e da chi legge.
     *
     * @param booking la prenotazione, già nel nuovo stato
     * @param previous lo stato di prima, oppure null se la prenotazione è appena stata creata
     * @throws IllegalArgumentException se la prenotazione manca
     */
    @Override
    public void onStatusChanged(Booking booking, BookingStatus previous) {
        if (booking == null) {
            throw new IllegalArgumentException("La prenotazione non può essere nulla");
        }
        LocalDateTime now = LocalDateTime.now(clock);
        notifications.add(new Notification(booking.getPassenger(), textForPassenger(booking),
                englishTextForPassenger(booking), now));
        notifications.add(new Notification(booking.getRide().getDriver(), textForDriver(booking),
                englishTextForDriver(booking), now));
        LOG.debug("Create due notifiche, per il passeggero e per il conducente (la prenotazione è ora {})",
                booking.getStatus());
    }

    /**
     * Restituisce le notifiche di un utente, dalla più recente alla meno recente (requisito FUN.13 e GUI.11).
     * Un utente senza ruolo non ha notifiche.
     *
     * @param user l'utente
     * @return le notifiche dell'utente, non modificabili
     * @throws IllegalArgumentException se l'utente manca
     */
    public List<Notification> getNotifications(User user) {
        if (user == null) {
            throw new IllegalArgumentException("L'utente non può essere nullo");
        }
        List<Notification> mine = new ArrayList<>();
        Role role = user.getRole();
        if (role != null) {
            for (Notification notification : notifications) {
                if (role.equals(notification.getRecipient())) {
                    mine.add(notification);
                }
            }
            Collections.reverse(mine);
        }
        return Collections.unmodifiableList(mine);
    }

    private String textForPassenger(Booking booking) {
        String ride = describe(booking);
        return switch (booking.getStatus()) {
            case REQUESTED -> "Hai chiesto un posto sul passaggio " + ride + ". Il conducente deve ancora rispondere.";
            case CONFIRMED -> "Il conducente ha accettato la tua richiesta per il passaggio " + ride + ".";
            case REJECTED -> "Il conducente ha rifiutato la tua richiesta per il passaggio " + ride + ".";
            case CANCELLED -> rideIsCancelled(booking)
                    ? "Il conducente ha annullato il passaggio " + ride + ": la tua prenotazione è annullata."
                    : "Hai annullato la tua prenotazione per il passaggio " + ride + ".";
            case EXPIRED -> "La tua richiesta per il passaggio " + ride
                    + " è scaduta: il conducente non ha risposto entro 48 ore.";
        };
    }

    private String textForDriver(Booking booking) {
        String ride = describe(booking);
        return switch (booking.getStatus()) {
            case REQUESTED -> "Hai ricevuto una richiesta di prenotazione per il passaggio " + ride + ".";
            case CONFIRMED -> "Hai accettato una richiesta per il passaggio " + ride + ".";
            case REJECTED -> "Hai rifiutato una richiesta per il passaggio " + ride + ".";
            case CANCELLED -> rideIsCancelled(booking)
                    ? "Hai annullato il passaggio " + ride + ": la prenotazione collegata è annullata."
                    : "Un passeggero ha annullato la prenotazione per il passaggio " + ride + ".";
            case EXPIRED -> "Una richiesta per il passaggio " + ride + " è scaduta: non hai risposto entro 48 ore.";
        };
    }

    private String englishTextForPassenger(Booking booking) {
        String ride = describeInEnglish(booking);
        return switch (booking.getStatus()) {
            case REQUESTED -> "You asked for a seat on the ride " + ride + ". The driver has not answered yet.";
            case CONFIRMED -> "The driver accepted your request for the ride " + ride + ".";
            case REJECTED -> "The driver rejected your request for the ride " + ride + ".";
            case CANCELLED -> rideIsCancelled(booking)
                    ? "The driver cancelled the ride " + ride + ": your booking is cancelled."
                    : "You cancelled your booking for the ride " + ride + ".";
            case EXPIRED -> "Your request for the ride " + ride
                    + " has expired: the driver did not answer within 48 hours.";
        };
    }

    private String englishTextForDriver(Booking booking) {
        String ride = describeInEnglish(booking);
        return switch (booking.getStatus()) {
            case REQUESTED -> "You received a booking request for the ride " + ride + ".";
            case CONFIRMED -> "You accepted a request for the ride " + ride + ".";
            case REJECTED -> "You rejected a request for the ride " + ride + ".";
            case CANCELLED -> rideIsCancelled(booking)
                    ? "You cancelled the ride " + ride + ": the linked booking is cancelled."
                    : "A passenger cancelled the booking for the ride " + ride + ".";
            case EXPIRED -> "A request for the ride " + ride + " has expired: you did not answer within 48 hours.";
        };
    }

    private static boolean rideIsCancelled(Booking booking) {
        return booking.getRide().getStatus() == RideStatus.CANCELLED;
    }

    /** Descrive il passaggio e i giorni prenotati, per esempio "Seriate-Dalmine alle 07:30 (lunedì, mercoledì)". */
    private static String describe(Booking booking) {
        return describe(booking, " alle ", day -> DAY_NAMES[day.getValue() - 1]);
    }

    /** La stessa descrizione in inglese, per esempio "Seriate-Dalmine at 07:30 (Monday, Wednesday)". */
    private static String describeInEnglish(Booking booking) {
        return describe(booking, " at ", day -> day.getDisplayName(TextStyle.FULL, Locale.ENGLISH));
    }

    private static String describe(Booking booking, String at, Function<DayOfWeek, String> dayName) {
        Ride ride = booking.getRide();
        List<String> days = new ArrayList<>();
        for (DayOfWeek day : booking.getDays()) {
            days.add(dayName.apply(day));
        }
        return ride.getDepartureZone().getName() + "-" + ride.getArrivalZone().getName()
                + at + TIME_FORMAT.format(ride.getDepartureTime()) + " (" + String.join(", ", days) + ")";
    }
}