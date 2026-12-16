package it.unibg.viavai.web;

/**
 * I dati scritti dal visitatore nella pagina di registrazione (requisiti FUN.1 e FUN.2).
 * Servono a Spring per leggere la form e a {@link RegistrationController} per controllarla.
 */
public class RegistrationForm {

    /** Nome scritto nella form. */
    private String firstName = "";

    /** Cognome scritto nella form. */
    private String lastName = "";

    /** Email scritta nella form. */
    private String email = "";

    /** Password scritta nella form. La pagina non la mostra mai di nuovo. */
    private String password = "";

    /** Ruolo scelto nella form: "driver" per il conducente, "passenger" per il passeggero. */
    private String role = "";

    /**
     * Crea una form vuota.
     */
    public RegistrationForm() {
    }

    /**
     * Restituisce il nome.
     *
     * @return il nome scritto nella form
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Imposta il nome.
     *
     * @param firstName il nome scritto nella form
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Restituisce il cognome.
     *
     * @return il cognome scritto nella form
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Imposta il cognome.
     *
     * @param lastName il cognome scritto nella form
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Restituisce l'email.
     *
     * @return l'email scritta nella form
     */
    public String getEmail() {
        return email;
    }

    /**
     * Imposta l'email.
     *
     * @param email l'email scritta nella form
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Restituisce la password.
     *
     * @return la password scritta nella form
     */
    public String getPassword() {
        return password;
    }

    /**
     * Imposta la password.
     *
     * @param password la password scritta nella form
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Restituisce il ruolo scelto.
     *
     * @return "driver" per il conducente, "passenger" per il passeggero
     */
    public String getRole() {
        return role;
    }

    /**
     * Imposta il ruolo scelto.
     *
     * @param role "driver" per il conducente, "passenger" per il passeggero
     */
    public void setRole(String role) {
        this.role = role;
    }
}