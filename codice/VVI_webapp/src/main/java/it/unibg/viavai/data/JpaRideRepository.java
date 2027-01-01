package it.unibg.viavai.data;

import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideRepository;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Salva i passaggi nel database H2 e li rilegge. Traduce le classi di VVI_core nelle righe delle tabelle
 * e viceversa, così VVI_core non conosce né Spring né il database.
 */
// @Component e non @Repository, come JpaUserRepository: così il tipo delle eccezioni non cambia
@Component
public class JpaRideRepository implements RideRepository {

    private final RideJpaRepository rides;
    private final UserJpaRepository users;
    private final VehicleJpaRepository vehicles;
    private final UserService userService;

    /**
     * Un solo oggetto per ogni passaggio finché l'applicazione è accesa (pattern Identity Map): così le
     * prenotazioni e le pagine lavorano sullo stesso passaggio.
     */
    private final Map<Long, Ride> loaded = new ConcurrentHashMap<>();

    /**
     * @param rides accesso alla tabella dei passaggi
     * @param users accesso alla tabella degli utenti
     * @param vehicles accesso alla tabella dei veicoli
     * @param userService il servizio che conosce i conducenti
     */
    public JpaRideRepository(RideJpaRepository rides, UserJpaRepository users, VehicleJpaRepository vehicles,
            UserService userService) {
        this.rides = rides;
        this.users = users;
        this.vehicles = vehicles;
        this.userService = userService;
    }

    @Override
    @Transactional
    public void save(Ride ride) {
        if (ride.getId() == null) {
            insert(ride);
        } else {
            rides.findById(ride.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Il passaggio non è nel database"))
                    .update(ride);
        }
    }

    @Override
    public Optional<Ride> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return rides.findById(id).map(this::toRide);
    }

    @Override
    public List<Ride> findAll() {
        return rides.findAll(Sort.by("id")).stream().map(this::toRide).toList();
    }

    private void insert(Ride ride) {
        User driver = userService.findByRole(ride.getDriver());
        if (driver == null || ride.getVehicle().getId() == null) {
            throw new IllegalArgumentException("Il conducente o il veicolo non sono registrati");
        }
        RideEntity row = rides.save(new RideEntity(ride, users.getReferenceById(driver.getId()),
                vehicles.getReferenceById(ride.getVehicle().getId())));
        ride.setId(row.getId());
        loaded.put(row.getId(), ride);
    }

    private Ride toRide(RideEntity row) {
        Ride ride = loaded.get(row.getId());
        if (ride != null) {
            return ride;
        }
        DriverRole driver = (DriverRole) userService.findByEmail(row.getDriver().getEmail()).getRole();
        Vehicle vehicle = driver.getVehicles().stream()
                .filter(car -> car.getId().equals(row.getVehicle().getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Il veicolo del passaggio non c'è più"));
        ride = new RideBuilder()
                .driver(driver)
                .vehicle(vehicle)
                .route(new Zone(row.getDepartureZone()), new Zone(row.getArrivalZone()))
                .schedule(row.getDepartureTime(), row.getWeekDays())
                .offeredSeats(row.getOfferedSeats())
                .price(row.getPrice())
                .meetingPoint(row.getMeetingPoint())
                .notes(row.getNotes())
                .tolls(row.getTolls())
                .luggage(row.getLuggage())
                .build();
        ride.setId(row.getId());
        ride.restore(row.getFreeSeats(), row.getStatus());
        loaded.putIfAbsent(row.getId(), ride);
        return loaded.get(row.getId());
    }
}