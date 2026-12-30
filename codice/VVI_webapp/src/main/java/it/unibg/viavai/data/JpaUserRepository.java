package it.unibg.viavai.data;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserRepository;
import it.unibg.viavai.user.Vehicle;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Salva utenti e veicoli nel database H2 e li rilegge. Traduce le classi di VVI_core nelle righe delle tabelle
 * e viceversa, così VVI_core non conosce né Spring né il database.
 */
// @Component e non @Repository: con @Repository Spring cambierebbe il tipo delle eccezioni lanciate qui
@Component
public class JpaUserRepository implements UserRepository {

    private final UserJpaRepository users;
    private final VehicleJpaRepository vehicles;

    /**
     * Un solo oggetto per ogni utente finché l'applicazione è accesa (pattern Identity Map): le altre classi,
     * per esempio BookingService, riconoscono un utente confrontando gli oggetti.
     */
    private final Map<Long, User> loaded = new ConcurrentHashMap<>();

    /**
     * @param users accesso alla tabella degli utenti
     * @param vehicles accesso alla tabella dei veicoli
     */
    public JpaUserRepository(UserJpaRepository users, VehicleJpaRepository vehicles) {
        this.users = users;
        this.vehicles = vehicles;
    }

    @Override
    public User findByEmail(String emailKey) {
        return users.findByEmailKey(emailKey)
                .map(row -> loaded.computeIfAbsent(row.getId(), id -> toUser(row)))
                .orElse(null);
    }

    @Override
    public User findByRole(Role role) {
        // un ruolo si ha in mano solo dopo aver caricato il suo utente: basta cercare tra quelli già caricati
        return loaded.values().stream().filter(user -> user.getRole() == role).findFirst().orElse(null);
    }

    @Override
    public void save(String emailKey, User user) {
        UserEntity.RoleType role = user.isDriver() ? UserEntity.RoleType.DRIVER : UserEntity.RoleType.PASSENGER;
        UserEntity row = users.save(new UserEntity(user.getFirstName(), user.getLastName(), user.getEmail(), emailKey,
                user.getPassword(), role));
        user.setId(row.getId());
        loaded.put(row.getId(), user);
    }

    @Override
    @Transactional
    public void saveVehicle(DriverRole driver, Vehicle vehicle) {
        User owner = loaded.values().stream()
                .filter(user -> user.getRole() == driver)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Il conducente non è registrato"));
        VehicleEntity row = vehicles.save(new VehicleEntity(vehicle.getModel(), vehicle.getPlate(),
                vehicle.getSeats(), users.getReferenceById(owner.getId())));
        vehicle.setId(row.getId());
    }

    private User toUser(UserEntity row) {
        User user = new User(row.getFirstName(), row.getLastName(), row.getEmail(), row.getPassword());
        user.setId(row.getId());
        if (row.getRole() == UserEntity.RoleType.DRIVER) {
            DriverRole driver = new DriverRole();
            for (VehicleEntity saved : vehicles.findByOwnerIdOrderById(row.getId())) {
                Vehicle vehicle = new Vehicle(saved.getModel(), saved.getPlate(), saved.getSeats());
                vehicle.setId(saved.getId());
                driver.addVehicle(vehicle);
            }
            user.setRole(driver);
        } else {
            user.setRole(new PassengerRole());
        }
        return user;
    }
}