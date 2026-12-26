package it.unibg.viavai.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Riga della tabella degli utenti. Il ruolo è una colonna, perché un utente ha un solo ruolo (requisito FUN.2).
 */
@Entity
@Table(name = "users")
public class UserEntity {

    /** Il ruolo come è scritto nella tabella. */
    public enum RoleType {
        /** Conducente. */
        DRIVER,
        /** Passeggero. */
        PASSENGER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String email;

    /** Email in minuscolo e senza spazi: è unica, così due utenti non hanno la stessa email (FUN.1). */
    @Column(nullable = false, unique = true)
    private String emailKey;

    /** Password come arriva dall'applicazione web, cioè già cifrata. */
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleType role;

    /** Costruttore richiesto da JPA. */
    protected UserEntity() {
    }

    /**
     * Crea la riga di un utente nuovo.
     *
     * @param firstName nome
     * @param lastName cognome
     * @param email email come l'ha scritta l'utente
     * @param emailKey email in minuscolo e senza spazi
     * @param password password cifrata
     * @param role ruolo
     */
    public UserEntity(String firstName, String lastName, String email, String emailKey, String password,
            RoleType role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.emailKey = emailKey;
        this.password = password;
        this.role = role;
    }

    /** @return identificativo */
    public Long getId() {
        return id;
    }

    /** @return nome */
    public String getFirstName() {
        return firstName;
    }

    /** @return cognome */
    public String getLastName() {
        return lastName;
    }

    /** @return email come l'ha scritta l'utente */
    public String getEmail() {
        return email;
    }

    /** @return password cifrata */
    public String getPassword() {
        return password;
    }

    /** @return ruolo */
    public RoleType getRole() {
        return role;
    }
}