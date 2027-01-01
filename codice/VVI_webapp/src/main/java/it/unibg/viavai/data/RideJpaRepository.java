package it.unibg.viavai.data;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso alla tabella dei passaggi. Bastano i metodi che Spring Data offre già.
 */
public interface RideJpaRepository extends JpaRepository<RideEntity, Long> {
	
}