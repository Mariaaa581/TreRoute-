package it.unibg.viavai.web;

import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.NotificationService;
import it.unibg.viavai.ride.RideRepository;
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
     * e l'unica tabella delle distanze dell'applicazione. I passaggi vengono salvati nel database.
     *
     * @param rideRepository dove vengono conservati i passaggi, che Spring ha già creato
     * @return il servizio dei passaggi
     */
    @Bean
    public RideService rideService(RideRepository rideRepository) {
        return new RideService(rideRepository);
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
     * Il servizio delle prenotazioni. Registra due osservatori (design pattern Observer), avvisati a ogni
     * cambio di stato di una prenotazione: il servizio delle notifiche (requisito FUN.13) e uno che salva nel
     * database i posti liberi del passaggio. Per ora le prenotazioni restano in memoria.
     *
     * @param notificationService il servizio delle notifiche, che Spring ha già creato
     * @param rideService il servizio dei passaggi, che Spring ha già creato
     * @return il servizio delle prenotazioni
     */
    @Bean
    public BookingService bookingService(NotificationService notificationService, RideService rideService) {
        BookingService bookingService = new BookingService();
        bookingService.addObserver(notificationService);
        bookingService.addObserver((booking, previousStatus) -> {
            // un passaggio non pubblicato non è nel database: succede solo in qualche test
            if (booking.getRide().getId() != null) {
                rideService.updateRide(booking.getRide());
            }
        });
        return bookingService;
    }
}