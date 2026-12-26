package it.unibg.viavai.user;

/**
 * Veicolo di un conducente, usato per pubblicare i passaggi (requisito FUN.4).
 */
public class Vehicle {

    /** Posti minimi di un veicolo: uno è del conducente e almeno uno si può offrire (FUN.8). */
    private static final int MIN_SEATS = 2;

    /** Identificativo del veicolo, assegnato quando verrà salvato nel database. */
    private Long id;

    /** Modello dell'auto, per esempio "Fiat Panda". */
    private String model;

    /** Targa dell'auto. */
    private String plate;

    /** Numero di posti dell'auto, conducente compreso. */
    private int seats;

    /**
     * Crea un veicolo senza dati.
     */
    public Vehicle() {
    }

    /**
     * Crea un veicolo.
     *
     * @param model modello dell'auto
     * @param plate targa dell'auto
     * @param seats numero di posti, conducente compreso (almeno 2)
     * @throws IllegalArgumentException se i posti sono meno di 2
     */
    public Vehicle(String model, String plate, int seats) {
        if (seats < MIN_SEATS) {
            throw new IllegalArgumentException("Un veicolo deve avere almeno " + MIN_SEATS + " posti");
        }
        this.model = model;
        this.plate = plate;
        this.seats = seats;
    }

    /**
     * Restituisce l'identificativo del veicolo.
     *
     * @return l'identificativo, oppure null se il veicolo non è ancora stato salvato
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Assegna l'identificativo: lo fa chi salva il veicolo nel database.
     *
     * @param id identificativo
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Restituisce il modello dell'auto.
     *
     * @return il modello
     */
    public String getModel() {
        return model;
    }

    /**
     * Restituisce la targa dell'auto.
     *
     * @return la targa
     */
    public String getPlate() {
        return plate;
    }

    /**
     * Restituisce il numero di posti dell'auto, conducente compreso.
     *
     * @return il numero di posti
     */
    public int getSeats() {
        return seats;
    }
}