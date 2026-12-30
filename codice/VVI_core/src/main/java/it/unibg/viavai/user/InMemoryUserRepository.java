package it.unibg.viavai.user;

import java.util.HashMap;
import java.util.Map;

/**
 * Conserva gli utenti in memoria: serve nei test di VVI_core e quando non c'è un database.
 */
public class InMemoryUserRepository implements UserRepository {

    /** Utenti salvati, per email scritta in minuscolo. */
    private final Map<String, User> usersByEmail = new HashMap<>();

    @Override
    public User findByEmail(String emailKey) {
        return usersByEmail.get(emailKey);
    }

    @Override
    public User findByRole(Role role) {
        return usersByEmail.values().stream().filter(user -> user.getRole() == role).findFirst().orElse(null);
    }

    @Override
    public void save(String emailKey, User user) {
        usersByEmail.put(emailKey, user);
    }

    @Override
    public void saveVehicle(DriverRole driver, Vehicle vehicle) {
        // niente da fare: in memoria i veicoli stanno già nel ruolo del conducente
    }
}