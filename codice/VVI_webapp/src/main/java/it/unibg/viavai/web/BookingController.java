package it.unibg.viavai.web;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.BookingStatus;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.UserService;
import java.security.Principal;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller delle prenotazioni del passeggero: la richiesta di un posto (indirizzo "/prenotazioni/nuova",
 * requisito FUN.10) con la sua pagina di conferma (GUI.12) e la pagina «Le mie prenotazioni» (indirizzo
 * "/prenotazioni", requisiti FUN.12 e GUI.9), con il passaggio, i giorni e lo stato di ogni prenotazione e
 * il pulsante per annullarla. Tutti questi indirizzi sono solo per i passeggeri (la regola è in
 * SecurityConfig) e ognuno vede e annulla solo le sue (NFR.4).
 */
@Controller
public class BookingController {

    /** Come si scrive l'orario di partenza. */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final UserService userService;
    private final RideService rideService;
    private final BookingService bookingService;
    private final MessageSource messageSource;

    /**
     * Crea il controller.
     *
     * @param userService    il servizio che conosce gli utenti
     * @param rideService    il servizio dei passaggi
     * @param bookingService il servizio delle prenotazioni
     * @param messageSource  i testi nelle due lingue
     */
    public BookingController(UserService userService, RideService rideService, BookingService bookingService,
            MessageSource messageSource) {
        this.userService = userService;
        this.rideService = rideService;
        this.bookingService = bookingService;
        this.messageSource = messageSource;
    }

    /**
     * Chi ha fatto l'accesso chiede un posto su un passaggio, per i giorni scelti (FUN.10). Se va bene si passa
     * alla pagina di conferma (GUI.12), con un indirizzo nuovo, così ricaricandola la richiesta non si ripete.
     * Se non si sceglie un giorno, se i posti sono finiti o se c'è già una richiesta per quel passaggio, si torna
     * al dettaglio con l'errore e non si crea niente.
     *
     * @param rideId    l'identificativo del passaggio
     * @param dayNames  i giorni scelti, per esempio MONDAY
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua scelta
     * @param redirect  dove si mettono i dati per la pagina di conferma
     * @return il passaggio alla conferma, oppure il ritorno al dettaglio con l'errore
     * @throws ResponseStatusException con 404 se il passaggio non c'è o è stato annullato
     */
    @PostMapping("/prenotazioni/nuova")
    public String requestSeat(@RequestParam("ride") Long rideId,
            @RequestParam(name = "days", required = false) List<String> dayNames,
            Principal principal, Locale locale, RedirectAttributes redirect) {
        Ride ride = rideService.findById(rideId)
                .filter(found -> found.getStatus() == RideStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String detail = "redirect:/passaggi/dettaglio/" + ride.getId();
        Set<DayOfWeek> days = chosenDays(ride, dayNames);
        if (days.isEmpty()) {
            return detail + "?noDays";
        }
        Booking booking;
        try {
            booking = bookingService.requestSeat(ride, passengerOf(principal), days);
        } catch (IllegalStateException e) {
            return detail + (ride.getFreeSeats() == 0 ? "?noSeats" : "?alreadyRequested");
        }
        redirect.addFlashAttribute("booking", row(booking, locale));
        return "redirect:/prenotazioni/inviata";
    }

    /**
     * La pagina di conferma, dopo la richiesta di un posto (GUI.12).
     *
     * @return il nome della pagina
     */
    @GetMapping("/prenotazioni/inviata")
    public String showRequestSent() {
        return "inviata";
    }

    /**
     * Mostra le prenotazioni di chi ha fatto l'accesso.
     *
     * @param model     i dati per la pagina
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua scelta
     * @return il nome della pagina
     */
    @GetMapping("/prenotazioni")
    public String showBookings(Model model, Principal principal, Locale locale) {
        List<Map<String, Object>> rows = bookingService.getBookingsForPassenger(passengerOf(principal)).stream()
                .map(booking -> row(booking, locale))
                .toList();
        model.addAttribute("bookings", rows);
        return "prenotazioni";
    }

    /**
     * Annulla una prenotazione di chi ha fatto l'accesso.
     *
     * @param id        l'identificativo della prenotazione
     * @param principal chi ha fatto l'accesso
     * @return il ritorno alla pagina, con l'esito
     * @throws ResponseStatusException con 404 se chi ha fatto l'accesso non ha una prenotazione con quel numero
     */
    @PostMapping("/prenotazioni/annulla")
    public String cancelBooking(@RequestParam("id") Long id, Principal principal) {
        Booking booking = bookingService.getBookingsForPassenger(passengerOf(principal)).stream()
                .filter(mine -> mine.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        try {
            bookingService.cancel(booking);
        } catch (IllegalStateException e) {
            return "redirect:/prenotazioni?notCancelled";
        }
        return "redirect:/prenotazioni?cancelled";
    }

    /** I giorni scelti, presi solo tra quelli in cui il passaggio parte. */
    private static Set<DayOfWeek> chosenDays(Ride ride, List<String> names) {
        Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        if (names != null) {
            ride.getWeekDays().stream()
                    .filter(day -> names.contains(day.name()))
                    .forEach(days::add);
        }
        return days;
    }

    private PassengerRole passengerOf(Principal principal) {
        return (PassengerRole) userService.findByEmail(principal.getName()).getRole();
    }

    private Map<String, Object> row(Booking booking, Locale locale) {
        Ride ride = booking.getRide();
        String days = booking.getDays().stream()
                .map(day -> day.getDisplayName(TextStyle.FULL, locale))
                .collect(Collectors.joining(", "));
        BookingStatus status = booking.getStatus();
        return Map.of(
                "id", booking.getId(),
                "route", ride.getDepartureZone().getName() + " - " + ride.getArrivalZone().getName(),
                "time", TIME_FORMAT.format(ride.getDepartureTime()),
                "days", days,
                "status", messageSource.getMessage("prenotazioni.stato." + status.name(), null, locale),
                "active", status == BookingStatus.REQUESTED || status == BookingStatus.CONFIRMED);
    }
}