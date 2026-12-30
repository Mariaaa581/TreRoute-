package it.unibg.viavai.user;

/**
 * Dove vengono conservati gli utenti e i loro veicoli (design pattern Repository). {@link UserService} conosce solo
 * questa interfaccia: la versione che usa il database sta in VVI_webapp, così VVI_core resta senza Spring e senza H2.
 */
public interface UserRepository {

    /**
     * Cerca un utente dalla sua email.
     *
     * @param emailKey l'email in minuscolo e senza spazi ai lati
     * @return l'utente, oppure null se non c'è
     */
    User findByEmail(String emailKey);

    /**
     * Cerca l'utente che ha un certo ruolo. Serve, per esempio, per scrivere il nome di chi ha chiesto un posto.
     *
     * @param role il ruolo cercato, proprio quell'oggetto
     * @return l'utente, oppure null se non c'è
     */
    User findByRole(Role role);

    /**
     * Salva un utente nuovo, con il suo ruolo.
     *
     * @param emailKey l'email in minuscolo e senza spazi ai lati, diversa per ogni utente
     * @param user l'utente da salvare, che ha già un ruolo
     */
    void save(String emailKey, User user);

    /**
     * Salva un veicolo di un conducente.
     *
     * @param driver il ruolo del conducente
     * @param vehicle il veicolo da salvare
     */
    void saveVehicle(DriverRole driver, Vehicle vehicle);
}