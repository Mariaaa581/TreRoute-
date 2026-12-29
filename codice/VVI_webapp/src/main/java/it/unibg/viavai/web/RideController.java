package it.unibg.viavai.web;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.ride.ZoneDistanceTable;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.security.Principal;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.springframework.context.MessageSource;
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
 */
@Controller
public class RideController {

    /** Lunghezza massima di ogni testo facoltativo, in caratteri. */
    private static final int MAX_TEXT_LENGTH = 200;

    /** Come si scrive l'orario di partenza. */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final UserService userService;
    private final RideService rideService;
    private final MessageSource messageSource;

    /**
     * Crea il controller.
     *
     * @param userService   il servizio che conosce gli utenti e i loro veicoli
     * @param rideService   il servizio dei passaggi
     * @param messageSource i testi nelle due lingue
     */
    public RideController(UserService userService, RideService rideService, MessageSource messageSource) {
        this.userService = userService;
        this.rideService = rideService;
        this.messageSource = messageSource;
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
        Vehicle vehicle = vehicleOf(driver, form.getVehicle());
        Zone from = zoneOf(form.getFrom());
        Zone to = zoneOf(form.getTo());
        LocalTime time = timeOf(form.getTime());
        Set<DayOfWeek> days = daysOf(form.getDays());
        int seats = numberOf(form.getSeats(), 0);
        BigDecimal price = priceOf(form.getPrice());
        BigDecimal max = maxPrice(from, to, seats);

        List<String> errors = new ArrayList<>();
        if (vehicle == null) {
            errors.add(text("passaggio.errore.veicolo", locale));
        }
        if (from == null || to == null) {
            errors.add(text("passaggio.errore.zone", locale));
        }
        if (time == null) {
            errors.add(text("passaggio.errore.orario", locale));
        }
        if (days.isEmpty()) {
            errors.add(text("passaggio.errore.giorni", locale));
        }
        if (vehicle != null && (seats < 1 || seats > vehicle.getSeats() - 1)) {
            errors.add(text("passaggio.errore.posti", locale, vehicle.getSeats() - 1));
        }
        if (price == null) {
            errors.add(text("passaggio.errore.prezzo", locale));
        } else if (max != null && price.compareTo(max) > 0) {
            errors.add(text("passaggio.errore.massimo", locale, euro(max, locale)));
        }
        if (Stream.of(form.getMeetingPoint(), form.getNotes(), form.getTolls(), form.getLuggage())
                .anyMatch(value -> value.length() > MAX_TEXT_LENGTH)) {
            errors.add(text("passaggio.errore.testi", locale, MAX_TEXT_LENGTH));
        }
        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("max", max == null ? "" : euro(max, locale));
            addChoices(model, driver, form, locale);
            return "pubblica";
        }
        Ride ride = rideService.publishRide(new RideBuilder()
                .driver(driver)
                .vehicle(vehicle)
                .route(from, to)
                .schedule(time, days)
                .offeredSeats(seats)
                .price(price)
                .meetingPoint(form.getMeetingPoint().trim())
                .notes(form.getNotes().trim())
                .tolls(form.getTolls().trim())
                .luggage(form.getLuggage().trim())
                .build());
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
        BigDecimal max = maxPrice(zoneOf(from), zoneOf(to), numberOf(seats, 0));
        return max == null ? "" : euro(max, locale);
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

    private BigDecimal maxPrice(Zone from, Zone to, int seats) {
        return from == null || to == null || seats < 1 ? null : rideService.maxPrice(from, to, seats);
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
                "price", euro(ride.getPrice(), locale));
    }

    private static Vehicle vehicleOf(DriverRole driver, String position) {
        int index = numberOf(position, -1);
        return index < 0 || index >= driver.getVehicles().size() ? null : driver.getVehicles().get(index);
    }

    private static Zone zoneOf(String name) {
        return ZoneDistanceTable.getInstance().getZones().stream()
                .filter(zone -> zone.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    private static LocalTime timeOf(String text) {
        try {
            return LocalTime.parse(text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static Set<DayOfWeek> daysOf(List<String> names) {
        return Arrays.stream(DayOfWeek.values())
                .filter(day -> names.contains(day.name()))
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(DayOfWeek.class)));
    }

    /** Il numero scritto, oppure il valore di riserva se il testo non è un numero intero. */
    private static int numberOf(String text, int otherwise) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return otherwise;
        }
    }

    /** Il prezzo scritto (con il punto o con la virgola), oppure null se non è un prezzo valido. */
    private static BigDecimal priceOf(String text) {
        try {
            BigDecimal price = new BigDecimal(text.trim().replace(',', '.'));
            return price.signum() < 0 || price.stripTrailingZeros().scale() > 2 ? null : price;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Un importo con due decimali, scritto come si usa nella lingua scelta. */
    private static String euro(BigDecimal amount, Locale locale) {
        NumberFormat format = NumberFormat.getNumberInstance(locale);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format.format(amount);
    }

    private String text(String key, Locale locale, Object... arguments) {
        return messageSource.getMessage(key, arguments, locale);
    }
}