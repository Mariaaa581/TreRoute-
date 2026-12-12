package it.unibg.viavai.user;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ruolo del conducente: può pubblicare i passaggi ma non prenotarli (requisito FUN.2)
 * e ha i suoi veicoli (requisito FUN.4).
 */
public class DriverRole extends Role {

    /** Veicoli registrati dal conducente. */
    private final List<Vehicle> vehicles = new ArrayList<>();

    /**
     * Crea il ruolo di conducente, senza veicoli.
     */
    public DriverRole() {
    }

    /**
     * Un conducente pubblica passaggi.
     *
     * @return sempre true
     */
    @Override
    public boolean canPublishRides() {
        return true;
    }

    /**
     * Un conducente non prenota passaggi.
     *
     * @return sempre false
     */
    @Override
    public boolean canBookRides() {
        return false;
    }

    /**
     * Aggiunge un veicolo al conducente.
     *
     * @param vehicle il veicolo da aggiungere
     * @throws IllegalArgumentException se il veicolo è null
     */
    public void addVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Il veicolo non può essere nullo");
        }
        vehicles.add(vehicle);
    }

    /**
     * Restituisce i veicoli del conducente.
     *
     * @return elenco dei veicoli, non modificabile dall'esterno
     */
    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }
}