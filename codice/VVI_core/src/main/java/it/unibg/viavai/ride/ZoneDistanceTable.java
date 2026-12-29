package it.unibg.viavai.ride;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * La tabella delle distanze tra le zone (requisito FUN.6). Ce n'è una sola per tutta l'applicazione
 * (design pattern Singleton): si ottiene con {@link #getInstance()} e si riempie con {@link #load(List)}.
 */
public class ZoneDistanceTable {

    /** L'unica tabella delle distanze. */
    private static final ZoneDistanceTable INSTANCE = new ZoneDistanceTable();

    /** Le distanze note, per ogni coppia di zone. */
    private volatile List<ZoneDistance> distances = List.of();

    /**
     * Il costruttore è privato: la tabella si ottiene solo con {@link #getInstance()}.
     */
    private ZoneDistanceTable() {
    }

    /**
     * Restituisce l'unica tabella delle distanze.
     *
     * @return la tabella delle distanze
     */
    public static ZoneDistanceTable getInstance() {
        return INSTANCE;
    }

    /**
     * Cerca la distanza tra due zone. Vale nei due sensi, e tra una zona e se stessa è zero.
     *
     * @param from la prima zona
     * @param to la seconda zona
     * @return i chilometri tra le due zone
     * @throws IllegalArgumentException se manca una zona o la distanza tra le due zone non è nella tabella
     */
    public BigDecimal getKm(Zone from, Zone to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Servono le due zone");
        }
        if (from.equals(to)) {
            return BigDecimal.ZERO;
        }
        for (ZoneDistance distance : distances) {
            boolean direct = distance.getFromZone().equals(from) && distance.getToZone().equals(to);
            boolean reverse = distance.getFromZone().equals(to) && distance.getToZone().equals(from);
            if (direct || reverse) {
                return distance.getKm();
            }
        }
        throw new IllegalArgumentException("La distanza tra " + from + " e " + to + " non è nella tabella");
    }

    /**
     * Riempie la tabella con le distanze date. Quelle che c'erano prima vengono tolte.
     *
     * @param newDistances le distanze da usare
     * @throws IllegalArgumentException se l'elenco manca o contiene una distanza null
     */
    public void load(List<ZoneDistance> newDistances) {
        if (newDistances == null) {
            throw new IllegalArgumentException("L'elenco delle distanze non può mancare");
        }
        for (ZoneDistance distance : newDistances) {
            if (distance == null) {
                throw new IllegalArgumentException("L'elenco delle distanze non può contenere valori nulli");
            }
        }
        this.distances = List.copyOf(newDistances);
    }
    
    /**
     * Le zone presenti nella tabella, in ordine alfabetico: servono per gli elenchi da cui si sceglie (GUI.4).
     *
     * @return le zone, senza ripetizioni
     */
    public List<Zone> getZones() {
        return distances.stream()
                .flatMap(distance -> Stream.of(distance.getFromZone(), distance.getToZone()))
                .distinct()
                .sorted(Comparator.comparing(Zone::getName))
                .toList();
    }
    
}