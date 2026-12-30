package it.unibg.viavai.user;

import java.util.Locale;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Servizio degli utenti: registra gli utenti e li ritrova dall'email (requisiti FUN.1 e FUN.2).
 * Utenti e veicoli sono conservati da un {@link UserRepository}: in memoria nei test di VVI_core,
 * nel database nell'applicazione web.
 */
public class UserService {

    /** Il registro dei messaggi di log di questo servizio (NFR.8). */
    private static final Logger LOG = LogManager.getLogger(UserService.class);

    /** Dove vengono conservati gli utenti. */
    private final UserRepository repository;

    /**
     * Crea il servizio con gli utenti in memoria, senza utenti registrati.
     */
    public UserService() {
        this(new InMemoryUserRepository());
    }

    /**
     * Crea il servizio che conserva gli utenti nel repository indicato.
     *
     * @param repository dove vengono conservati gli utenti
     */
    public UserService(UserRepository repository) {
        this.repository = repository;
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
    // synchronized: due registrazioni nello stesso momento con la stessa email non passano tutte e due
    public synchronized User register(User user, Role role) {
        if (user == null || user.getEmail() == null || role == null) {
            throw new IllegalArgumentException("Servono un utente con la sua email e un ruolo");
        }
        String key = normalize(user.getEmail());
        if (repository.findByEmail(key) != null) {
            LOG.warn("Registrazione rifiutata: l'email è già usata da un altro utente");
            throw new IllegalArgumentException("L'email è già usata da un altro utente");
        }
        user.setRole(role);
        repository.save(key, user);
        LOG.info("Registrato un nuovo utente con il ruolo {}", user.isDriver() ? "conducente" : "passeggero");
        return user;
    }

    /**
     * Aggiunge un veicolo a un conducente (FUN.4).
     *
     * @param driver il ruolo del conducente
     * @param vehicle il veicolo da aggiungere
     * @throws IllegalArgumentException se il conducente o il veicolo mancano
     */
    public void addVehicle(DriverRole driver, Vehicle vehicle) {
        if (driver == null) {
            throw new IllegalArgumentException("Il conducente non può essere nullo");
        }
        if (vehicle == null) {
            throw new IllegalArgumentException("Il veicolo non può essere nullo");
        }
        repository.saveVehicle(driver, vehicle);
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
        return repository.findByEmail(normalize(email));
    }

    /**
     * Cerca l'utente che ha un certo ruolo, per esempio il passeggero di una prenotazione.
     *
     * @param role il ruolo cercato
     * @return l'utente, oppure null se il ruolo manca o non è di nessun utente
     */
    public User findByRole(Role role) {
        if (role == null) {
            return null;
        }
        return repository.findByRole(role);
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}