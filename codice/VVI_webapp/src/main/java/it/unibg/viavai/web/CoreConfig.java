package it.unibg.viavai.web;

import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.NotificationService;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.user.UserRepository;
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
     * Utenti e veicoli vengono salvati nel database.
     *
     * @param userRepository dove vengono conservati gli utenti, che Spring ha già creato
     * @return il servizio degli utenti
     */
    @Bean
    public UserService userService(UserRepository userRepository) {
        return new UserService(userRepository);
    }

    /**
     * Il servizio dei passaggi: pubblica, cerca e annulla i passaggi. Usa la regola di condivisione delle spese
     * e l'unica tabella delle distanze dell'applicazione. Per ora i passaggi restano in memoria.
     *
     * @return il servizio dei passaggi
     */
    @Bean
    public RideService rideService() {
        return new RideService();
    }

    /**
     * Il servizio delle notifiche: ogni utente vede le sue (requisito FUN.13). Per ora le notifiche restano
     * in memoria.
     *
     * @return il servizio delle notifiche
     */
    @Bean
    public NotificationService notificationService() {
        return new NotificationService();
    }

    /**
     * Il servizio delle prenotazioni. Registra il servizio delle notifiche come osservatore (design pattern
     * Observer): a ogni cambio di stato di una prenotazione le notifiche partono da sole (requisito FUN.13).
     * Per ora le prenotazioni restano in memoria.
     *
     * @param notificationService il servizio delle notifiche, che Spring ha già creato
     * @return il servizio delle prenotazioni
     */
    @Bean
    public BookingService bookingService(NotificationService notificationService) {
        BookingService bookingService = new BookingService();
        bookingService.addObserver(notificationService);
        return bookingService;
    }
}