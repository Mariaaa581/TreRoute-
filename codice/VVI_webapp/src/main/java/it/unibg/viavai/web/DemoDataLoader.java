package it.unibg.viavai.web;

import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.ride.ZoneDistance;
import it.unibg.viavai.ride.ZoneDistanceTable;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Carica i dati di prova quando l'applicazione parte (requisito NFR.6): le distanze tra le zone, prese dal file
 * Distanze_zone.csv, un conducente con un veicolo, un passeggero e qualche passaggio. Il database è in memoria,
 * quindi i dati si ricreano a ogni avvio. Gli account di prova sono scritti nel README.
 */
@Component
public class DemoDataLoader implements ApplicationRunner {

    /** L'email del conducente di prova. */
    static final String DRIVER_EMAIL = "conducente@viavai.example";

    /** L'email del passeggero di prova. */
    static final String PASSENGER_EMAIL = "passeggero@viavai.example";

    /** La password degli account di prova: sono account finti, quindi si può scrivere nel README. */
    static final String DEMO_PASSWORD = "viavai2026";

    /** I posti offerti in ogni passaggio di prova. */
    private static final int OFFERED_SEATS = 3;

    /** Il registro dei messaggi di log (NFR.8). */
    private static final Logger LOG = LogManager.getLogger(DemoDataLoader.class);

    private final UserService userService;
    private final RideService rideService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Crea il caricatore dei dati di prova.
     *
     * @param userService     il servizio degli utenti
     * @param rideService     il servizio dei passaggi
     * @param passwordEncoder chi cifra le password
     */
    public DemoDataLoader(UserService userService, RideService rideService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.rideService = rideService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Carica le distanze e poi i dati di prova. Spring chiama questo metodo quando l'applicazione è partita.
     *
     * @param args gli argomenti dell'avvio, che qui non servono
     * @throws IOException se il file delle distanze non si legge
     */
    @Override
    public void run(ApplicationArguments args) throws IOException {
        List<ZoneDistance> distances = readDistances(new ClassPathResource("Distanze_zone.csv").getInputStream());
        ZoneDistanceTable.getInstance().load(distances);
        addDemoData();
        LOG.info("Dati di prova pronti: {} distanze tra le zone", distances.size());
    }

    /**
     * Legge le distanze da un file CSV con le colonne zona_a;zona_b;km_stimati;km_verificati. Se i chilometri
     * verificati ci sono valgono quelli, altrimenti quelli stimati.
     *
     * @param input il contenuto del file, in UTF-8
     * @return le distanze lette
     * @throws IOException se il file non si legge
     */
    static List<ZoneDistance> readDistances(InputStream input) throws IOException {
        List<ZoneDistance> distances = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            reader.readLine(); // la prima riga ha i nomi delle colonne
            String line = reader.readLine();
            while (line != null) {
                if (!line.isBlank()) {
                    String[] columns = line.split(";", -1);
                    String km = columns[3].isBlank() ? columns[2] : columns[3];
                    distances.add(new ZoneDistance(new Zone(columns[0]), new Zone(columns[1]),
                            new BigDecimal(km.trim().replace(',', '.'))));
                }
                line = reader.readLine();
            }
        }
        return distances;
    }

    private void addDemoData() {
        if (userService.findByEmail(DRIVER_EMAIL) != null) {
            return;
        }
        DriverRole driver = new DriverRole();
        register("Marco", "Rossi", DRIVER_EMAIL, driver);
        register("Giulia", "Bianchi", PASSENGER_EMAIL, new PassengerRole());
        Vehicle car = new Vehicle("Fiat Panda", "DEMO001", 5);
        userService.addVehicle(driver, car);

        Set<DayOfWeek> workdays = EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY);
        publish(driver, car, "Seriate", "Bergamo", LocalTime.of(7, 30), workdays);
        publish(driver, car, "Bergamo", "Seriate", LocalTime.of(17, 30), workdays);
        publish(driver, car, "Bergamo", "Treviglio", LocalTime.of(9, 0), EnumSet.of(DayOfWeek.SATURDAY));
    }

    private void register(String firstName, String lastName, String email, Role role) {
        userService.register(new User(firstName, lastName, email, passwordEncoder.encode(DEMO_PASSWORD)), role);
    }

    private void publish(DriverRole driver, Vehicle car, String from, String to, LocalTime time,
            Set<DayOfWeek> days) {
        Zone departure = new Zone(from);
        Zone arrival = new Zone(to);
        rideService.publishRide(new RideBuilder()
                .driver(driver)
                .vehicle(car)
                .route(departure, arrival)
                .schedule(time, days)
                .offeredSeats(OFFERED_SEATS)
                .price(rideService.maxPrice(departure, arrival, OFFERED_SEATS))
                .meetingPoint("Parcheggio della stazione")
                .build());
    }
}