package it.unibg.viavai.web;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.BookingStatus;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.UserService;
import java.security.Principal;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller della pagina «Le mie prenotazioni» (indirizzo "/prenotazioni", requisiti FUN.12 e GUI.9): il
 * passeggero vede il passaggio, i giorni e lo stato di ogni sua prenotazione e può annullarla. La pagina è
 * solo per i passeggeri (la regola è in SecurityConfig) e ognuno vede e annulla solo le sue (NFR.4).
 */
@Controller
public class BookingController {

    /** Come si scrive l'orario di partenza. */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final UserService userService;
    private final BookingService bookingService;
    private final MessageSource messageSource;

    /**
     * Crea il controller.
     *
     * @param userService    il servizio che conosce gli utenti
     * @param bookingService il servizio delle prenotazioni
     * @param messageSource  i testi nelle due lingue
     */
    public BookingController(UserService userService, BookingService bookingService, MessageSource messageSource) {
        this.userService = userService;
        this.bookingService = bookingService;
        this.messageSource = messageSource;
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