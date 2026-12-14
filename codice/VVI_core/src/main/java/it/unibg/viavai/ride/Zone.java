package it.unibg.viavai.ride;

/**
 * Una delle zone in cui è divisa la provincia di Bergamo: si usa come partenza o arrivo di un passaggio
 * (requisito FUN.5). Due zone con lo stesso nome sono la stessa zona.
 */
public class Zone {

    /** Identificativo della zona, assegnato quando verrà salvata nel database. */
    private Long id;

    /** Nome della zona, per esempio "Seriate". */
    private final String name;

    /**
     * Crea una zona.
     *
     * @param name il nome della zona
     * @throws IllegalArgumentException se il nome manca o è vuoto
     */
    public Zone(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("La zona deve avere un nome");
        }
        this.name = name.trim();
    }

    /**
     * Restituisce l'identificativo della zona.
     *
     * @return l'identificativo, oppure null se la zona non è ancora stata salvata
     */
    public Long getId() {
        return id;
    }

    /**
     * Restituisce il nome della zona.
     *
     * @return il nome, senza spazi all'inizio e alla fine
     */
    public String getName() {
        return name;
    }

    /**
     * Due zone sono uguali se hanno lo stesso nome.
     *
     * @param other l'altro oggetto da confrontare
     * @return true se è una zona con lo stesso nome
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Zone zone && name.equals(zone.name);
    }

    /**
     * Calcolato dal nome, come {@link #equals(Object)}.
     *
     * @return il codice hash della zona
     */
    @Override
    public int hashCode() {
        return name.hashCode();
    }

    /**
     * Il testo della zona è il suo nome.
     *
     * @return il nome della zona
     */
    @Override
    public String toString() {
        return name;
    }
}