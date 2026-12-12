package it.unibg.viavai.user;

/**
 * Ruolo del passeggero: può prenotare i passaggi ma non pubblicarli (requisito FUN.2).
 */
public class PassengerRole extends Role {

    /**
     * Crea il ruolo di passeggero.
     */
    public PassengerRole() {
    }

    /**
     * Un passeggero non pubblica passaggi.
     *
     * @return sempre false
     */
    @Override
    public boolean canPublishRides() {
        return false;
    }

    /**
     * Un passeggero può prenotare passaggi.
     *
     * @return sempre true
     */
    @Override
    public boolean canBookRides() {
        return true;
    }
}