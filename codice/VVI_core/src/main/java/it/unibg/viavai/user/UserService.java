package it.unibg.viavai.user;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Servizio degli utenti: registra gli utenti e li ritrova dall'email (requisiti FUN.1 e FUN.2).
 * Per ora gli utenti restano in memoria. Quando arriverà il database, cambierà solo il modo di salvarli.
 */
public class UserService {

    /** Il registro dei messaggi di log di questo servizio (NFR.8). */
    private static final Logger LOG = LogManager.getLogger(UserService.class);

    /** Utenti registrati, per email scritta in minuscolo. */
    private final Map<String, User> usersByEmail = new HashMap<>();

    /**
     * Crea il servizio, senza utenti registrati.
     */
    public UserService() {
    }

    /**
     * Registra un utente con il ruolo scelto. L'email non può essere già usata da un altro utente,
     * senza distinguere tra maiuscole e minuscole (FUN.1).
     *
     * @param user l'utente da registrare
     * @param role il ruolo scelto: conducente o passeggero (FUN.2)
     * @return l'utente registrato, con il ruolo assegnato
     * @throws IllegalArgumentException se l'utente, la sua email o il ruolo mancano,
     *     oppure se l'email è già usata
     */
    public User register(User user, Role role) {
        if (user == null || user.getEmail() == null || role == null) {
            throw new IllegalArgumentException("Servono un utente con la sua email e un ruolo");
        }
        String key = normalize(user.getEmail());
        if (usersByEmail.containsKey(key)) {
            LOG.warn("Registrazione rifiutata: l'email è già usata da un altro utente");
            throw new IllegalArgumentException("L'email è già usata da un altro utente");
        }
        user.setRole(role);
        usersByEmail.put(key, user);
        LOG.info("Registrato un nuovo utente con il ruolo {}", user.isDriver() ? "conducente" : "passeggero");
        return user;
    }

    /**
     * Aggiunge un veicolo a un conducente (FUN.4).
     *
     * @param driver il ruolo del conducente
     * @param vehicle il veicolo da aggiungere
     * @throws IllegalArgumentException se il conducente manca o il veicolo è null
     */
    public void addVehicle(DriverRole driver, Vehicle vehicle) {
        if (driver == null) {
            throw new IllegalArgumentException("Il conducente non può essere nullo");
        }
        driver.addVehicle(vehicle);
        LOG.info("Aggiunto un veicolo a un conducente (posti: {})", vehicle.getSeats());
    }

    /**
     * Cerca un utente registrato dalla sua email, senza distinguere tra maiuscole e minuscole.
     *
     * @param email l'email da cercare
     * @return l'utente, oppure null se non c'è
     */
    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        return usersByEmail.get(normalize(email));
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}