package it.unibg.viavai.booking;

import it.unibg.viavai.user.Role;
import java.time.LocalDateTime;

/**
 * Una notifica per un utente: dice che è cambiato lo stato di una prenotazione (requisito FUN.13).
 * Il destinatario è il ruolo dell'utente (conducente o passeggero): ogni utente ha un solo ruolo (FUN.2)
 * e il passaggio e la prenotazione conoscono i ruoli, non gli utenti.
 * Si crea con {@link NotificationService}.
 */
public class Notification {

    /** Identificativo della notifica, assegnato quando verrà salvata nel database. */
    private Long id;

    /** Il ruolo dell'utente a cui è indirizzata la notifica. */
    private final Role recipient;

    /** Il testo della notifica. */
    private final String text;

    /** Il momento in cui la notifica è stata creata. */
    private final LocalDateTime createdAt;

    /**
     * Crea una notifica. La usa solo {@link NotificationService}.
     *
     * @param recipient il ruolo dell'utente a cui è indirizzata
     * @param text il testo
     * @param createdAt il momento della creazione
     */
    Notification(Role recipient, String text, LocalDateTime createdAt) {
        this.recipient = recipient;
        this.text = text;
        this.createdAt = createdAt;
    }

    /**
     * Restituisce l'identificativo della notifica.
     *
     * @return l'identificativo, oppure null se la notifica non è ancora stata salvata
     */
    public Long getId() {
        return id;
    }

    /**
     * Restituisce il destinatario.
     *
     * @return il ruolo dell'utente a cui è indirizzata la notifica
     */
    public Role getRecipient() {
        return recipient;
    }

    /**
     * Restituisce il testo.
     *
     * @return il testo della notifica
     */
    public String getText() {
        return text;
    }

    /**
     * Restituisce il momento della creazione.
     *
     * @return quando è stata creata la notifica
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}