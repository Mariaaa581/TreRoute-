package it.unibg.viavai.user;

/**
 * Veicolo di un conducente, usato per pubblicare i passaggi (requisito FUN.4).
 */
public class Vehicle {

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

}