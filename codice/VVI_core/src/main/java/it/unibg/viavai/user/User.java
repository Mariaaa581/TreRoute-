package it.unibg.viavai.user;

/**
 * Utente registrato di Viavai: ha nome, cognome, email, password e un solo ruolo,
 * conducente o passeggero (requisiti FUN.1 e FUN.2).
 */
public class User {

    /** Identificativo dell'utente, assegnato quando verrà salvato nel database. */
    private Long id;

    /** Nome dell'utente. */
    private String firstName;

    /** Cognome dell'utente. */
    private String lastName;

    /** Email dell'utente: serve per accedere e non può essere usata da un altro utente (FUN.1). */
    private String email;

    /** Password dell'utente. Quando useremo Spring Security verrà salvata cifrata. */
    private String password;

    /** Ruolo dell'utente: un utente ha un solo ruolo (FUN.2). */
    private Role role;

    /**
     * Crea un utente senza dati.
     */
    public User() {
    }

    /**
     * Crea un utente senza ruolo.
     *
     * @param firstName nome
     * @param lastName cognome
     * @param email email
     * @param password password
     */
    public User(String firstName, String lastName, String email, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }

    /**
     * Restituisce l'identificativo dell'utente.
     *
     * @return l'identificativo, oppure null se l'utente non è ancora stato salvato
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Assegna l'identificativo: lo fa chi salva l'utente nel database.
     *
     * @param id identificativo
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Restituisce il nome.
     *
     * @return il nome
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Restituisce il cognome.
     *
     * @return il cognome
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Restituisce l'email.
     *
     * @return l'email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Restituisce la password.
     *
     * @return la password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Restituisce il ruolo dell'utente.
     *
     * @return il ruolo, oppure null se non ne ha ancora uno
     */
    public Role getRole() {
        return role;
    }

    /**
     * Assegna il ruolo all'utente. Un utente ha un solo ruolo: se ne aveva già uno, viene sostituito.
     *
     * @param role il nuovo ruolo
     */
    public void setRole(Role role) {
        this.role = role;
    }

    /**
     * Dice se l'utente è un conducente.
     *
     * @return true se il suo ruolo è quello di conducente
     */
    public boolean isDriver() {
        return role instanceof DriverRole;
    }

    /**
     * Dice se l'utente è un passeggero.
     *
     * @return true se il suo ruolo è quello di passeggero
     */
    public boolean isPassenger() {
        return role instanceof PassengerRole;
    }
}