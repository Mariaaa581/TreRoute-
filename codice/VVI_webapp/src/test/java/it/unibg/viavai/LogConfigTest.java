package it.unibg.viavai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.config.Configuration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Controlla che l'applicazione usi il file log4j2.xml: i messaggi vanno sullo schermo e nel file, e i nostri
 * servizi scrivono da INFO in su (requisito NFR.8).
 */
@SpringBootTest
class LogConfigTest {

    private static Configuration configurazione() {
        return ((LoggerContext) LogManager.getContext(false)).getConfiguration();
    }

    @Test
    void iMessaggiVannoSulloSchermoENelFile() {
        assertNotNull(configurazione().getAppender("Schermo"));
        assertNotNull(configurazione().getAppender("File"));
    }

    @Test
    void iNostriServiziScrivonoDaInfoInSu() {
        Level livello = configurazione().getLoggerConfig("it.unibg.viavai.booking.BookingService").getLevel();

        assertEquals(Level.INFO, livello);
    }
}