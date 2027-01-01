package it.unibg.viavai.web;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.net.URI;
import java.security.Principal;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST dei passaggi: un conducente pubblica un passaggio inviando un JSON con POST a /api/passaggi, con la
 * sua email e password (le regole di accesso sono in SecurityConfig). I controlli sono gli stessi della pagina
 * «Pubblica un passaggio» (NFR.3). Si può provare con Postman.
 */
@RestController
@RequestMapping("/api/passaggi")
public class RideApiController {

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
    public RideApiController(UserService userService, RideService rideService, RideChecker checker) {
        this.userService = userService;
        this.rideService = rideService;
        this.checker = checker;
    }

    /**
     * Pubblica un passaggio (requisiti FUN.5-FUN.8).
     *
     * @param data      i dati del passaggio
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua dei messaggi di errore
     * @return 201 con il passaggio pubblicato, oppure 400 con l'elenco degli errori
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> publish(@RequestBody NewRide data, Principal principal, Locale locale) {
        DriverRole driver = (DriverRole) userService.findByEmail(principal.getName()).getRole();
        RideChecker.Result result = checker.check(data.toForm(), driver, vehicleOf(driver, data.vehicle()),
                locale);
        if (!result.errors().isEmpty()) {
            return ResponseEntity.badRequest().body(new Errors(result.errors()));
        }
        Ride ride = rideService.publishRide(result.ride());
        return ResponseEntity.created(URI.create("/passaggi/dettaglio/" + ride.getId()))
                .body(PublishedRide.of(ride));
    }

    /** Il veicolo del conducente con quella targa, oppure null se non è uno dei suoi. */
    private static Vehicle vehicleOf(DriverRole driver, String plate) {
        String wanted = Objects.requireNonNullElse(plate, "").replaceAll("\\s", "");
        return driver.getVehicles().stream()
                .filter(vehicle -> vehicle.getPlate().equalsIgnoreCase(wanted))
                .findFirst()
                .orElse(null);
    }

    /**
     * I dati di un passaggio da pubblicare, come arrivano nel JSON. Sono testi, come nella pagina, così i
     * controlli sono gli stessi; i numeri si possono scrivere anche senza virgolette.
     *
     * @param vehicle      la targa di un veicolo del conducente
     * @param from         il nome della zona di partenza
     * @param to           il nome della zona di arrivo
     * @param time         l'orario di partenza, per esempio 07:45
     * @param days         i giorni, per esempio MONDAY
     * @param seats        i posti offerti
     * @param price        il prezzo per persona a viaggio, in euro
     * @param meetingPoint il punto d'incontro, facoltativo
     * @param notes        le note, facoltative
     * @param tolls        i pedaggi, facoltativi
     * @param luggage      i bagagli, facoltativi
     */
    public record NewRide(String vehicle, String from, String to, String time, List<String> days, String seats,
            String price, String meetingPoint, String notes, String tolls, String luggage) {

        private RideForm toForm() {
            RideForm form = new RideForm();
            form.setFrom(orEmpty(from));
            form.setTo(orEmpty(to));
            form.setTime(orEmpty(time));
            form.setDays(days == null ? List.of() : days);
            form.setSeats(orEmpty(seats));
            form.setPrice(orEmpty(price));
            form.setMeetingPoint(orEmpty(meetingPoint));
            form.setNotes(orEmpty(notes));
            form.setTolls(orEmpty(tolls));
            form.setLuggage(orEmpty(luggage));
            return form;
        }

        private static String orEmpty(String text) {
            return Objects.requireNonNullElse(text, "");
        }
    }

    /**
     * Il passaggio pubblicato, restituito in JSON.
     *
     * @param id    l'identificativo del passaggio
     * @param from  la zona di partenza
     * @param to    la zona di arrivo
     * @param time  l'orario di partenza
     * @param days  i giorni
     * @param seats i posti offerti
     * @param price il prezzo per persona a viaggio, in euro
     */
    public record PublishedRide(Long id, String from, String to, String time, List<DayOfWeek> days, int seats,
            BigDecimal price) {

        private static PublishedRide of(Ride ride) {
            return new PublishedRide(ride.getId(), ride.getDepartureZone().getName(),
                    ride.getArrivalZone().getName(), TIME_FORMAT.format(ride.getDepartureTime()),
                    ride.getWeekDays().stream().sorted().toList(), ride.getOfferedSeats(), ride.getPrice());
        }
    }

    /**
     * La risposta quando i dati non vanno bene.
     *
     * @param errors i messaggi di errore
     */
    public record Errors(List<String> errors) {
    }
}