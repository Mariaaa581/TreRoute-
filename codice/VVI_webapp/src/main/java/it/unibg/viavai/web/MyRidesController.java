package it.unibg.viavai.web;

import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.user.DriverRole;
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
 * Controller della pagina «I miei passaggi» del conducente (indirizzo "/passaggi/miei", requisiti GUI.13 e
 * FUN.14). La vedono solo i conducenti (regola in SecurityConfig), e ognuno vede e annulla solo i propri
 * passaggi (NFR.4).
 */
@Controller
public class MyRidesController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final UserService userService;
    private final RideService rideService;
    private final BookingService bookingService;

    /**
     * Crea il controller.
     *
     * @param userService    il servizio degli utenti
     * @param rideService    il servizio dei passaggi
     * @param bookingService il servizio delle prenotazioni
     */
    public MyRidesController(UserService userService, RideService rideService, BookingService bookingService) {
        this.userService = userService;
        this.rideService = rideService;
        this.bookingService = bookingService;
    }

    /**
     * Mostra i passaggi attivi di chi ha fatto l'accesso.
     *
     * @param model     i dati per la pagina
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua scelta
     * @return il nome della pagina
     */
    @GetMapping("/passaggi/miei")
    public String showRides(Model model, Principal principal, Locale locale) {
        List<Map<String, Object>> rows = rideService.getRidesForDriver(driverOf(principal)).stream()
                .filter(ride -> ride.getStatus() == RideStatus.ACTIVE)
                .map(ride -> row(ride, locale))
                .toList();
        model.addAttribute("rides", rows);
        return "miei";
    }

    /**
     * Annulla un passaggio: si annullano anche le prenotazioni collegate e i passeggeri ricevono una notifica
     * (FUN.14). Un passaggio già annullato non cambia.
     *
     * @param id        l'identificativo del passaggio
     * @param principal chi ha fatto l'accesso
     * @return il ritorno alla pagina, con il messaggio di conferma
     * @throws ResponseStatusException con 404 se il passaggio non è tra quelli di chi ha fatto l'accesso
     */
    @PostMapping("/passaggi/miei/annulla")
    public String cancelRide(@RequestParam("id") Long id, Principal principal) {
        Ride ride = rideService.getRidesForDriver(driverOf(principal)).stream()
                .filter(found -> found.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (ride.getStatus() == RideStatus.ACTIVE) {
            rideService.cancelRide(ride);
            bookingService.cancelAllForRide(ride);
        }
        return "redirect:/passaggi/miei?cancelled";
    }

    /** Il ruolo di chi ha fatto l'accesso: qui arrivano solo i conducenti (regola in SecurityConfig). */
    private DriverRole driverOf(Principal principal) {
        return (DriverRole) userService.findByEmail(principal.getName()).getRole();
    }

    private static Map<String, Object> row(Ride ride, Locale locale) {
        String days = ride.getWeekDays().stream()
                .map(day -> day.getDisplayName(TextStyle.FULL, locale))
                .collect(Collectors.joining(", "));
        return Map.of(
                "id", ride.getId(),
                "route", ride.getDepartureZone().getName() + " - " + ride.getArrivalZone().getName(),
                "time", TIME_FORMAT.format(ride.getDepartureTime()),
                "days", days,
                "freeSeats", ride.getFreeSeats(),
                "price", ride.getPrice());
    }
}