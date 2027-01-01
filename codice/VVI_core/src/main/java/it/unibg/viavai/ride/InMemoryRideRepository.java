package it.unibg.viavai.ride;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Conserva i passaggi in memoria: serve nei test di VVI_core e quando non c'è un database.
 */
public class InMemoryRideRepository implements RideRepository {

    /** I passaggi salvati, anche quelli annullati. */
    private final List<Ride> rides = new CopyOnWriteArrayList<>();

    /** L'ultimo identificativo dato a un passaggio. */
    private final AtomicLong lastId = new AtomicLong();

    @Override
    public void save(Ride ride) {
        // un passaggio già salvato non ha bisogno di niente: in memoria c'è proprio quell'oggetto
        if (ride.getId() == null) {
            ride.setId(lastId.incrementAndGet());
            rides.add(ride);
        }
    }

    @Override
    public Optional<Ride> findById(Long id) {
        return rides.stream().filter(ride -> ride.getId().equals(id)).findFirst();
    }

    @Override
    public List<Ride> findAll() {
        return List.copyOf(rides);
    }
}