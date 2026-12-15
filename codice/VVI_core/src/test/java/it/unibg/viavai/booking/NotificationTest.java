package it.unibg.viavai.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import it.unibg.viavai.user.PassengerRole;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void laNotificaTieneDestinatarioTestoEMomentoDellaCreazione() {
        PassengerRole destinatario = new PassengerRole();
        LocalDateTime momento = LocalDateTime.of(2026, 12, 14, 10, 0);

        Notification notifica = new Notification(destinatario, "La tua richiesta è stata accettata.", momento);

        assertSame(destinatario, notifica.getRecipient());
        assertEquals("La tua richiesta è stata accettata.", notifica.getText());
        assertEquals(momento, notifica.getCreatedAt());
        assertNull(notifica.getId());
    }
}