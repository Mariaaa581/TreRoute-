package it.unibg.viavai.web;

/**
 * I dati scritti nella pagina «I miei veicoli» (requisito FUN.4). Servono a Spring per leggere la form e a
 * {@link VehicleController} per controllarla. Anche i posti sono un testo: così, se qualcosa è sbagliato,
 * la pagina può mostrare di nuovo quello che era scritto (GUI.6).
 */
public class VehicleForm {

    /** Modello scritto nella form. */
    private String model = "";

    /** Targa scritta nella form. */
    private String plate = "";

    /** Numero di posti scritto nella form, compreso il conducente. */
    private String seats = "";

    /**
     * Crea una form vuota.
     */
    public VehicleForm() {
    }

    /**
     * Restituisce il modello.
     *
     * @return il modello scritto nella form
     */
    public String getModel() {
        return model;
    }

    /**
     * Imposta il modello.
     *
     * @param model il modello scritto nella form
     */
    public void setModel(String model) {
        this.model = model;
    }

    /**
     * Restituisce la targa.
     *
     * @return la targa scritta nella form
     */
    public String getPlate() {
        return plate;
    }

    /**
     * Imposta la targa.
     *
     * @param plate la targa scritta nella form
     */
    public void setPlate(String plate) {
        this.plate = plate;
    }

    /**
     * Restituisce il numero di posti.
     *
     * @return il numero di posti scritto nella form
     */
    public String getSeats() {
        return seats;
    }

    /**
     * Imposta il numero di posti.
     *
     * @param seats il numero di posti scritto nella form
     */
    public void setSeats(String seats) {
        this.seats = seats;
    }
}