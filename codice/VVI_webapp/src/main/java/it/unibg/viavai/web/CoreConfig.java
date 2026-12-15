package it.unibg.viavai.web;

import it.unibg.viavai.user.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Rende disponibili a Spring le classi di VVI_core, che non conoscono Spring.
 */
@Configuration
public class CoreConfig {

    /**
     * Il servizio degli utenti: ce n'è uno solo per tutta l'applicazione.
     * Per ora gli utenti restano in memoria.
     *
     * @return il servizio degli utenti
     */
    @Bean
    public UserService userService() {
        return new UserService();
    }
}