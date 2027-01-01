package it.unibg.viavai.web;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.ZoneDistanceTable;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller della pubblicazione di un passaggio (indirizzo "/passaggi/nuovo", requisiti FUN.5-FUN.8). La
 * pagina è solo per i conducenti (la regola è in SecurityConfig). Se i dati non vanno bene, la pagina si
 * mostra di nuovo con i messaggi di errore, nella lingua scelta, e con quello che era già scritto (GUI.6).
 * I controlli sui dati li fa RideChecker, come per l'API REST.
 */
@Controller
public class RideController {

    /** Come si scrive l'orario di partenza. */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final UserService userService;
    private final RideService rideService;
    private final RideChecker checker;

    /**
     * Crea il controller.
     *
     * @param userService il servizio che conosce gli utenti e i loro veicoli
     * @param rideService il servizio dei passaggi
     * @param checker     i controlli sui dati del passaggio
     */
    public RideController(UserService userService, RideService rideService, RideChecker checker) {
        this.userService = userService;
        this.rideService = rideService;
        this.checker = checker;
    }

    /**
     * Mostra la form vuota.
     *
     * @param model     i dati per la pagina
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua scelta
     * @return il nome della pagina
     */
    @GetMapping("/passaggi/nuovo")
    public String showForm(Model model, Principal principal, Locale locale) {
        RideForm form = new RideForm();
        model.addAttribute("form", form);
        addChoices(model, driverOf(principal), form, locale);
        return "pubblica";
    }

    /**
     * Controlla i dati e pubblica il passaggio. Se è tutto giusto si passa alla pagina di conferma (GUI.12),
     * con un indirizzo nuovo, così ricaricandola il passaggio non viene pubblicato un'altra volta.
     *
     * @param form      i dati scritti nella pagina
     * @param model     i dati per la pagina
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua scelta
     * @param redirect  dove si mettono i dati per la pagina di conferma
     * @return la pagina con gli errori, oppure il passaggio alla conferma
     */
    @PostMapping("/passaggi/nuovo")
    public String publish(@ModelAttribute("form") RideForm form, Model model, Principal principal, Locale locale,
            RedirectAttributes redirect) {
        DriverRole driver = driverOf(principal);
        RideChecker.Result result = checker.check(form, driver, vehicleOf(driver, form.getVehicle()), locale);
        if (!result.errors().isEmpty()) {
            model.addAttribute("errors", result.errors());
            model.addAttribute("max", result.max() == null ? "" : RideChecker.euro(result.max(), locale));
            addChoices(model, driver, form, locale);
            return "pubblica";
        }
        Ride ride = rideService.publishRide(result.ride());
        redirect.addFlashAttribute("ride", summary(ride, locale));
        return "redirect:/passaggi/pubblicato";
    }

    /**
     * La pagina di conferma, dopo la pubblicazione (GUI.12).
     *
     * @return il nome della pagina
     */
    @GetMapping("/passaggi/pubblicato")
    public String showConfirmation() {
        return "pubblicato";
    }

    /**
     * Il prezzo massimo per le zone e i posti scelti, che la pagina chiede mentre si compila la form (GUI.5).
     *
     * @param from   il nome della zona di partenza
     * @param to     il nome della zona di arrivo
     * @param seats  i posti offerti
     * @param locale la lingua scelta
     * @return il massimo in euro, oppure un testo vuoto se mancano dei dati
     */
    @GetMapping("/passaggi/nuovo/massimo")
    @ResponseBody
    public String showMaxPrice(@RequestParam("from") String from, @RequestParam("to") String to,
            @RequestParam("seats") String seats, Locale locale) {
        BigDecimal max = checker.maxPrice(from, to, seats);
        return max == null ? "" : RideChecker.euro(max, locale);
    }

    /** Il ruolo di chi ha fatto l'accesso: qui arrivano solo i conducenti (regola in SecurityConfig). */
    private DriverRole driverOf(Principal principal) {
        return (DriverRole) userService.findByEmail(principal.getName()).getRole();
    }

    /** Gli elenchi da cui si sceglie: veicoli, zone (GUI.4) e giorni nella lingua scelta. */
    private void addChoices(Model model, DriverRole driver, RideForm form, Locale locale) {
        List<Vehicle> vehicles = driver.getVehicles();
        model.addAttribute("vehicles", IntStream.range(0, vehicles.size())
                .mapToObj(index -> Map.of(
                        "value", String.valueOf(index),
                        "label", vehicles.get(index).getModel() + " - " + vehicles.get(index).getPlate()))
                .toList());
        model.addAttribute("zones", ZoneDistanceTable.getInstance().getZones());
        model.addAttribute("days", Arrays.stream(DayOfWeek.values())
                .map(day -> Map.of(
                        "value", day.name(),
                        "label", day.getDisplayName(TextStyle.FULL, locale),
                        "checked", form.getDays().contains(day.name())))
                .toList());
    }

    private Map<String, Object> summary(Ride ride, Locale locale) {
        String days = ride.getWeekDays().stream()
                .map(day -> day.getDisplayName(TextStyle.FULL, locale))
                .collect(Collectors.joining(", "));
        return Map.of(
                "route", ride.getDepartureZone().getName() + " - " + ride.getArrivalZone().getName(),
                "time", TIME_FORMAT.format(ride.getDepartureTime()),
                "days", days,
                "seats", ride.getOfferedSeats(),
                "price", RideChecker.euro(ride.getPrice(), locale));
    }

    private static Vehicle vehicleOf(DriverRole driver, String position) {
        int index = RideChecker.numberOf(position, -1);
        return index < 0 || index >= driver.getVehicles().size() ? null : driver.getVehicles().get(index);
    }
}