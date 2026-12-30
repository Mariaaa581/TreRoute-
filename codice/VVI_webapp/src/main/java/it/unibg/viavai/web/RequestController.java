package it.unibg.viavai.web;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.BookingStatus;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import java.security.Principal;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller della pagina «Richieste» (indirizzo "/richieste", requisiti FUN.11 e GUI.10): il conducente vede
 * le richieste in attesa per i suoi passaggi e le accetta o le rifiuta. La pagina è solo per i conducenti
 * (la regola è in SecurityConfig) e ognuno vede e decide solo le richieste dei suoi passaggi (NFR.4).
 */
@Controller
public class RequestController {

    /** Come si scrive l'orario di partenza. */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final UserService userService;
    private final BookingService bookingService;

    /**
     * Crea il controller.
     *
     * @param userService    il servizio che conosce gli utenti
     * @param bookingService il servizio delle prenotazioni
     */
    public RequestController(UserService userService, BookingService bookingService) {
        this.userService = userService;
        this.bookingService = bookingService;
    }

    /**
     * Mostra le richieste in attesa per i passaggi di chi ha fatto l'accesso.
     *
     * @param model     i dati per la pagina
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua scelta
     * @return il nome della pagina
     */
    @GetMapping("/richieste")
    public String showRequests(Model model, Principal principal, Locale locale) {
        List<Map<String, Object>> rows = bookingService.getBookingsForDriver(driverOf(principal)).stream()
                .filter(booking -> booking.getStatus() == BookingStatus.REQUESTED)
                .map(booking -> row(booking, locale))
                .toList();
        model.addAttribute("requests", rows);
        return "richieste";
    }

    /**
     * Accetta una richiesta, se c'è ancora un posto libero.
     *
     * @param id        l'identificativo della prenotazione
     * @param principal chi ha fatto l'accesso
     * @return il ritorno alla pagina, con l'esito
     * @throws ResponseStatusException con 404 se la richiesta non è di un passaggio di chi ha fatto l'accesso
     */
    @PostMapping("/richieste/accetta")
    public String acceptRequest(@RequestParam("id") Long id, Principal principal) {
        Booking booking = bookingOf(principal, id);
        if (booking.getStatus() != BookingStatus.REQUESTED) {
            return "redirect:/richieste?notPending";
        }
        try {
            bookingService.accept(booking);
        } catch (IllegalStateException e) {
            // i posti sono finiti: la richiesta resta in attesa (FUN.11)
            return "redirect:/richieste?full";
        }
        return "redirect:/richieste?accepted";
    }

    /**
     * Rifiuta una richiesta.
     *
     * @param id        l'identificativo della prenotazione
     * @param principal chi ha fatto l'accesso
     * @return il ritorno alla pagina, con l'esito
     * @throws ResponseStatusException con 404 se la richiesta non è di un passaggio di chi ha fatto l'accesso
     */
    @PostMapping("/richieste/rifiuta")
    public String rejectRequest(@RequestParam("id") Long id, Principal principal) {
        Booking booking = bookingOf(principal, id);
        if (booking.getStatus() != BookingStatus.REQUESTED) {
            return "redirect:/richieste?notPending";
        }
        bookingService.reject(booking);
        return "redirect:/richieste?rejected";
    }

    private DriverRole driverOf(Principal principal) {
        return (DriverRole) userService.findByEmail(principal.getName()).getRole();
    }

    private Booking bookingOf(Principal principal, Long id) {
        return bookingService.getBookingsForDriver(driverOf(principal)).stream()
                .filter(booking -> booking.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Map<String, Object> row(Booking booking, Locale locale) {
        Ride ride = booking.getRide();
        String days = booking.getDays().stream()
                .map(day -> day.getDisplayName(TextStyle.FULL, locale))
                .collect(Collectors.joining(", "));
        User passenger = userService.findByRole(booking.getPassenger());
        String name = passenger == null ? "-" : passenger.getFirstName() + " " + passenger.getLastName();
        return Map.of(
                "id", booking.getId(),
                "passenger", name,
                "route", ride.getDepartureZone().getName() + " - " + ride.getArrivalZone().getName(),
                "time", TIME_FORMAT.format(ride.getDepartureTime()),
                "days", days,
                "freeSeats", ride.getFreeSeats());
    }
}