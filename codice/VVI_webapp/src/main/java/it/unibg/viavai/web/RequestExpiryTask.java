package it.unibg.viavai.web;

import it.unibg.viavai.booking.BookingService;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * Il timer della scadenza delle richieste (requisito FUN.15). Ogni minuto chiede a BookingService di far
 * scadere le richieste senza risposta da 48 ore: passano nello stato "scaduta" e gli osservatori mandano le
 * notifiche a passeggero e conducente (FUN.13). Una richiesta scade quindi al massimo circa un minuto dopo
 * le 48 ore.
 */
@Configuration
@EnableScheduling
public class RequestExpiryTask {

    private final BookingService bookingService;

    /**
     * Crea il timer.
     *
     * @param bookingService il servizio delle prenotazioni
     */
    public RequestExpiryTask(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /** Fa scadere le richieste vecchie: la prima volta un minuto dopo l'avvio, poi ogni minuto. */
    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "PT1M")
    public void expireOldRequests() {
        bookingService.expireOldRequests();
    }
}