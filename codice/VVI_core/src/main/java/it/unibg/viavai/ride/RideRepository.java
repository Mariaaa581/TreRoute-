package it.unibg.viavai.ride;

import java.util.List;
import java.util.Optional;

/**
 * Dove vengono conservati i passaggi (design pattern Repository). {@link RideService} conosce solo questa
 * interfaccia: la versione che usa il database sta in VVI_webapp, così VVI_core resta senza Spring e senza H2.
 */
public interface RideRepository {

    /**
     * Salva un passaggio. Se è nuovo, cioè senza identificativo, gliene assegna uno; altrimenti aggiorna
     * i posti liberi e lo stato.
     *
     * @param ride il passaggio da salvare
     */
    void save(Ride ride);

    /**
     * Cerca un passaggio dal suo identificativo.
     *
     * @param id l'identificativo del passaggio
     * @return il passaggio, sempre lo stesso oggetto, oppure vuoto se non c'è
     */
    Optional<Ride> findById(Long id);

    /**
     * Restituisce tutti i passaggi, anche quelli annullati, nell'ordine in cui sono stati salvati.
     *
     * @return i passaggi, forse nessuno
     */
    List<Ride> findAll();
}