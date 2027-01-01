package it.unibg.viavai.web;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.ride.ZoneDistanceTable;
import jakarta.servlet.http.HttpServletRequest;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * Controller della ricerca dei passaggi (indirizzo "/passaggi/cerca", requisiti FUN.9 e GUI.7) e del dettaglio
 * di un passaggio ("/passaggi/dettaglio/{id}", GUI.8). Le due pagine sono libere, anche per i visitatori (la regola
 * è in SecurityConfig). La ricerca la fa RideService: qui si leggono i dati e si preparano le pagine. Dal
 * dettaglio il passeggero chiede un posto (FUN.10): la richiesta la riceve BookingController.
 */
@Controller
public class SearchController {

    private final RideService rideService;

    /**
     * Crea il controller.
     *
     * @param rideService il servizio dei passaggi
     */
    public SearchController(RideService rideService) {
        this.rideService = rideService;
    }

    /**
     * Mostra la form e, se sono stati scritti i dati, i passaggi trovati.
     *
     * @param from   il nome della zona di partenza
     * @param to     il nome della zona di arrivo
     * @param day    il giorno della settimana, per esempio MONDAY
     * @param time   l'orario da cui cercare, per esempio 07:30
     * @param model  i dati per la pagina
     * @param locale la lingua scelta
     * @return il nome della pagina
     */
    @GetMapping("/passaggi/cerca")
    public String search(@RequestParam(name = "from", required = false) String from,
            @RequestParam(name = "to", required = false) String to,
            @RequestParam(name = "day", required = false) String day,
            @RequestParam(name = "time", required = false) String time,
            Model model, Locale locale) {
        model.addAttribute("zones", ZoneDistanceTable.getInstance().getZones());
        model.addAttribute("days", Arrays.stream(DayOfWeek.values())
                .map(value -> Map.of(
                        "value", value.name(),
                        "label", value.getDisplayName(TextStyle.FULL, locale)))
                .toList());
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("day", day);
        model.addAttribute("time", time);
        if (from == null && to == null && day == null && time == null) {
            return "cerca"; // prima visita: solo la form
        }
        Zone departure = zoneOf(from);
        Zone arrival = zoneOf(to);
        DayOfWeek weekDay = dayOf(day);
        LocalTime fromTime = timeOf(time);
        if (departure == null || arrival == null || weekDay == null || fromTime == null) {
            model.addAttribute("incomplete", true);
        } else {
            model.addAttribute("results", rideService.search(departure, arrival, weekDay, fromTime).stream()
                    .map(ride -> row(ride, locale))
                    .toList());
        }
        return "cerca";
    }

    /**
     * Mostra tutti i dati di un passaggio, anche quelli facoltativi (GUI.8). Al passeggero che ha fatto
     * l'accesso la pagina mostra anche la form per chiedere un posto (FUN.10).
     *
     * @param id      l'identificativo del passaggio
     * @param model   i dati per la pagina
     * @param locale  la lingua scelta
     * @param request la richiesta della pagina, per sapere se chi guarda è un passeggero
     * @return il nome della pagina
     * @throws ResponseStatusException con 404 se il passaggio non c'è o è stato annullato
     */
    @GetMapping("/passaggi/dettaglio/{id}")
    public String showRide(@PathVariable("id") Long id, Model model, Locale locale, HttpServletRequest request) {
        Ride ride = rideService.findById(id)
                .filter(found -> found.getStatus() == RideStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("ride", ride);
        model.addAttribute("days", daysOf(ride, locale));
        model.addAttribute("passenger", request.isUserInRole("PASSENGER"));
        model.addAttribute("rideDays", ride.getWeekDays().stream()
                .sorted()
                .map(value -> Map.of(
                        "value", value.name(),
                        "label", value.getDisplayName(TextStyle.FULL, locale)))
                .toList());
        return "dettaglio";
    }

    private static Zone zoneOf(String name) {
        return name == null || name.isBlank() ? null : new Zone(name);
    }

    private static DayOfWeek dayOf(String name) {
        return Arrays.stream(DayOfWeek.values())
                .filter(value -> value.name().equals(name))
                .findFirst()
                .orElse(null);
    }

    private static LocalTime timeOf(String text) {
        try {
            return text == null ? null : LocalTime.parse(text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** I giorni del passaggio, scritti nella lingua scelta. */
    private static String daysOf(Ride ride, Locale locale) {
        return ride.getWeekDays().stream()
                .map(value -> value.getDisplayName(TextStyle.FULL, locale))
                .collect(Collectors.joining(", "));
    }

    private static Map<String, Object> row(Ride ride, Locale locale) {
        return Map.of(
                "id", ride.getId(),
                "route", ride.getDepartureZone().getName() + " - " + ride.getArrivalZone().getName(),
                "time", ride.getDepartureTime().toString(),
                "days", daysOf(ride, locale),
                "freeSeats", ride.getFreeSeats(),
                "price", ride.getPrice());
    }
}