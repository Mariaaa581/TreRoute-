package it.unibg.viavai.data;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso alla tabella dei veicoli. Le query le scrive Spring Data dal nome dei metodi.
 */
public interface VehicleJpaRepository extends JpaRepository<VehicleEntity, Long> {

    /**
     * @param ownerId identificativo del conducente
     * @return i veicoli del conducente, nell'ordine in cui sono stati aggiunti
     */
    List<VehicleEntity> findByOwnerIdOrderById(Long ownerId);
}