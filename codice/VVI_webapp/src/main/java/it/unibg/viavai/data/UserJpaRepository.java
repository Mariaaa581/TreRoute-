package it.unibg.viavai.data;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accesso alla tabella degli utenti. Le query le scrive Spring Data dal nome dei metodi.
 */
public interface UserJpaRepository extends JpaRepository<UserEntity, Long> {

    /**
     * @param emailKey email in minuscolo e senza spazi
     * @return la riga dell'utente, se c'è
     */
    Optional<UserEntity> findByEmailKey(String emailKey);
}