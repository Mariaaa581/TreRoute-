package it.unibg.viavai.user;

/**
 * Ruolo di un utente: conducente o passeggero (requisito FUN.2).
 * Il ruolo decide cosa può fare l'utente: il conducente pubblica i passaggi, il passeggero li prenota.
 */
public abstract class Role {

    /** Identificativo del ruolo, assegnato quando verrà salvato nel database. */
    private Long id;

    /**
     * Crea un ruolo.
     */
    public Role() {
    }

    /**
     * Dice se chi ha questo ruolo può pubblicare passaggi.
     *
     * @return true se può pubblicarli
     */
    public abstract boolean canPublishRides();

    /**
     * Dice se chi ha questo ruolo può prenotare passaggi.
     *
     * @return true se può prenotarli
     */
    public abstract boolean canBookRides();
}