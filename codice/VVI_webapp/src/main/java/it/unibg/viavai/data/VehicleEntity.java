package it.unibg.viavai.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Riga della tabella dei veicoli. Ogni veicolo appartiene a un utente conducente (requisito FUN.4).
 */
@Entity
@Table(name = "vehicles")
public class VehicleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private String plate;

    @Column(nullable = false)
    private int seats;

    /** Il conducente a cui appartiene il veicolo. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private UserEntity owner;

    /** Costruttore richiesto da JPA. */
    protected VehicleEntity() {
    }

    /**
     * Crea la riga di un veicolo nuovo.
     *
     * @param model modello
     * @param plate targa
     * @param seats posti, conducente compreso
     * @param owner il conducente
     */
    public VehicleEntity(String model, String plate, int seats, UserEntity owner) {
        this.model = model;
        this.plate = plate;
        this.seats = seats;
        this.owner = owner;
    }

    /** @return identificativo */
    public Long getId() {
        return id;
    }

    /** @return modello */
    public String getModel() {
        return model;
    }

    /** @return targa */
    public String getPlate() {
        return plate;
    }

    /** @return posti, conducente compreso */
    public int getSeats() {
        return seats;
    }
}