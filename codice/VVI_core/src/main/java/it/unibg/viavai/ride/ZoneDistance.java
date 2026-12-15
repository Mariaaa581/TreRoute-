package it.unibg.viavai.ride;

import java.math.BigDecimal;

/**
 * La distanza in chilometri tra due zone. Da questa distanza parte il calcolo del prezzo massimo
 * di un passaggio (requisito FUN.6).
 */
public class ZoneDistance {

    /** Identificativo della distanza, assegnato quando verrà salvata nel database. */
    private Long id;

    /** Una delle due zone. */
    private final Zone fromZone;

    /** L'altra zona. */
    private final Zone toZone;

    /** Distanza in chilometri. */
    private final BigDecimal km;

    /**
     * Crea la distanza tra due zone. La distanza vale nei due sensi: da A a B è uguale a da B ad A.
     *
     * @param fromZone la prima zona
     * @param toZone la seconda zona
     * @param km i chilometri tra le due zone
     * @throws IllegalArgumentException se manca una zona o i chilometri mancano o sono negativi
     */
    public ZoneDistance(Zone fromZone, Zone toZone, BigDecimal km) {
        if (fromZone == null || toZone == null) {
            throw new IllegalArgumentException("Servono le due zone");
        }
        if (km == null || km.signum() < 0) {
            throw new IllegalArgumentException("I chilometri non possono mancare né essere negativi");
        }
        this.fromZone = fromZone;
        this.toZone = toZone;
        this.km = km;
    }

    /**
     * Restituisce l'identificativo della distanza.
     *
     * @return l'identificativo, oppure null se la distanza non è ancora stata salvata
     */
    public Long getId() {
        return id;
    }

    /**
     * Restituisce la prima zona.
     *
     * @return la zona di partenza
     */
    public Zone getFromZone() {
        return fromZone;
    }

    /**
     * Restituisce la seconda zona.
     *
     * @return la zona di arrivo
     */
    public Zone getToZone() {
        return toZone;
    }

    /**
     * Restituisce i chilometri tra le due zone.
     *
     * @return la distanza in chilometri
     */
    public BigDecimal getKm() {
        return km;
    }
}