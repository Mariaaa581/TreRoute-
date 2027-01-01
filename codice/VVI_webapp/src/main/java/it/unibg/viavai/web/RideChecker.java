package it.unibg.viavai.web;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.ride.ZoneDistanceTable;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

/**
 * I controlli sui dati di un passaggio da pubblicare (requisiti FUN.5-FUN.8). Li usano sia la pagina
 * «Pubblica un passaggio» sia l'API REST: così il prezzo massimo non si può aggirare (NFR.3).
 */
@Component
public class RideChecker {

    /** Lunghezza massima di ogni testo facoltativo, in caratteri. */
    private static final int MAX_TEXT_LENGTH = 200;

    private final RideService rideService;
    private final MessageSource messageSource;

    /**
     * Crea il controllore.
     *
     * @param rideService   il servizio dei passaggi, che calcola il prezzo massimo
     * @param messageSource i testi nelle due lingue
     */
    public RideChecker(RideService rideService, MessageSource messageSource) {
        this.rideService = rideService;
        this.messageSource = messageSource;
    }

    /**
     * Controlla i dati di un passaggio.
     *
     * @param form    i dati scritti dal conducente
     * @param driver  il conducente
     * @param vehicle il veicolo scelto, oppure null se non è uno dei suoi
     * @param locale  la lingua dei messaggi di errore
     * @return gli errori trovati e, se non ce ne sono, il passaggio da pubblicare
     */
    public Result check(RideForm form, DriverRole driver, Vehicle vehicle, Locale locale) {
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
            return new Result(errors, max, null);
        }
        Ride ride = new RideBuilder()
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
                .build();
        return new Result(errors, max, ride);
    }

    /**
     * Il prezzo massimo per le zone e i posti scritti.
     *
     * @param from  il nome della zona di partenza
     * @param to    il nome della zona di arrivo
     * @param seats i posti offerti
     * @return il massimo in euro, oppure null se mancano dei dati
     */
    public BigDecimal maxPrice(String from, String to, String seats) {
        return maxPrice(zoneOf(from), zoneOf(to), numberOf(seats, 0));
    }

    /** Un importo con due decimali, scritto come si usa nella lingua scelta. */
    static String euro(BigDecimal amount, Locale locale) {
        NumberFormat format = NumberFormat.getNumberInstance(locale);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format.format(amount);
    }

    /** Il numero scritto, oppure il valore di riserva se il testo non è un numero intero. */
    static int numberOf(String text, int otherwise) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return otherwise;
        }
    }

    private BigDecimal maxPrice(Zone from, Zone to, int seats) {
        return from == null || to == null || seats < 1 ? null : rideService.maxPrice(from, to, seats);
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

    /** Il prezzo scritto (con il punto o con la virgola), oppure null se non è un prezzo valido. */
    private static BigDecimal priceOf(String text) {
        try {
            BigDecimal price = new BigDecimal(text.trim().replace(',', '.'));
            return price.signum() < 0 || price.stripTrailingZeros().scale() > 2 ? null : price;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String text(String key, Locale locale, Object... arguments) {
        return messageSource.getMessage(key, arguments, locale);
    }

    /**
     * Il risultato dei controlli.
     *
     * @param errors gli errori nella lingua scelta, nessuno se i dati vanno bene
     * @param max    il prezzo massimo, oppure null se non si può calcolare
     * @param ride   il passaggio da pubblicare, oppure null se ci sono errori
     */
    public record Result(List<String> errors, BigDecimal max, Ride ride) {
    }
}