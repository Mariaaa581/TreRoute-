package it.unibg.viavai.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import it.unibg.viavai.user.PassengerRole;
import java.time.LocalDateTime;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class NotificationTest {

    @Test
    void laNotificaTieneDestinatarioTestoEMomentoDellaCreazione() {
        PassengerRole destinatario = new PassengerRole();
        LocalDateTime momento = LocalDateTime.of(2026, 12, 14, 10, 0);

        Notification notifica = new Notification(destinatario, "La tua richiesta è stata accettata.",
                "Your request was accepted.", momento);

        assertSame(destinatario, notifica.getRecipient());
        assertEquals("La tua richiesta è stata accettata.", notifica.getText());
        assertEquals(momento, notifica.getCreatedAt());
        assertNull(notifica.getId());
    }

    @Test
    void ilTestoSiSceglieInBaseAllaLingua() {
        Notification notifica = new Notification(new PassengerRole(), "Ciao", "Hello",
                LocalDateTime.of(2026, 12, 14, 10, 0));

        assertEquals("Hello", notifica.getText(Locale.ENGLISH));
        assertEquals("Hello", notifica.getText(Locale.UK));
        assertEquals("Ciao", notifica.getText(Locale.ITALIAN));
        assertEquals("Ciao", notifica.getText(Locale.FRENCH));
    }
}