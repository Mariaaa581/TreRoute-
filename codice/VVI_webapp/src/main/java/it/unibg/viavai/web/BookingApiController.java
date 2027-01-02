package it.unibg.viavai.web;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.RideStatus;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.UserService;
import java.security.Principal;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * API REST delle prenotazioni: un passeggero chiede un posto inviando un JSON con POST a /api/prenotazioni,
 * con la sua email e password (le regole di accesso sono in SecurityConfig). Le regole sono quelle della
 * pagina di dettaglio del passaggio (FUN.10). Si può provare con Postman.
 */
@RestController
@RequestMapping("/api/prenotazioni")
public class BookingApiController {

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
    public BookingApiController(UserService userService, RideService rideService, BookingService bookingService,
            MessageSource messageSource) {
        this.userService = userService;
        this.rideService = rideService;
        this.bookingService = bookingService;
        this.messageSource = messageSource;
    }

    /**
     * Chiede un posto su un passaggio, per i giorni scelti (FUN.10). Contano solo i giorni in cui il passaggio
     * parte, come nella pagina.
     *
     * @param data      il passaggio e i giorni scelti
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua dei messaggi di errore
     * @return 201 con la prenotazione; 400 se non c'è nessun giorno valido; 409 se i posti sono finiti o se
     *         c'è già una richiesta per quel passaggio
     * @throws ResponseStatusException con 404 se il passaggio non c'è o è stato annullato
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Object> requestSeat(@RequestBody NewBooking data, Principal principal, Locale locale) {
        Ride ride = rideService.findById(data.ride())
                .filter(found -> found.getStatus() == RideStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<String> names = Objects.requireNonNullElse(data.days(), List.of());
        Set<DayOfWeek> days = ride.getWeekDays().stream()
                .filter(day -> names.contains(day.name()))
                .collect(Collectors.toSet());
        if (days.isEmpty()) {
            return error(HttpStatus.BAD_REQUEST, "dettaglio.errore.giorni", locale);
        }
        PassengerRole passenger = (PassengerRole) userService.findByEmail(principal.getName()).getRole();
        Booking booking;
        try {
            booking = bookingService.requestSeat(ride, passenger, days);
        } catch (IllegalStateException e) {
            return error(HttpStatus.CONFLICT,
                    ride.getFreeSeats() == 0 ? "dettaglio.errore.postiFiniti" : "dettaglio.errore.giaChiesto",
                    locale);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(BookingData.of(booking));
    }

    private ResponseEntity<Object> error(HttpStatus status, String key, Locale locale) {
        String message = messageSource.getMessage(key, null, locale);
        return ResponseEntity.status(status).body(new RideApiController.Errors(List.of(message)));
    }

    /**
     * La richiesta di un posto, come arriva nel JSON.
     *
     * @param ride l'identificativo del passaggio
     * @param days i giorni scelti, per esempio MONDAY
     */
    public record NewBooking(Long ride, List<String> days) {
    }

    /**
     * La prenotazione creata, restituita in JSON.
     *
     * @param id     l'identificativo della prenotazione
     * @param ride   l'identificativo del passaggio
     * @param days   i giorni prenotati
     * @param status lo stato, per esempio REQUESTED
     */
    public record BookingData(Long id, Long ride, List<DayOfWeek> days, String status) {

        private static BookingData of(Booking booking) {
            return new BookingData(booking.getId(), booking.getRide().getId(),
                    booking.getDays().stream().sorted().toList(), booking.getStatus().name());
        }
    }
}