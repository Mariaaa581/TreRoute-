package it.unibg.viavai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Controlla che l'applicazione web parta senza errori.
 */
@SpringBootTest
class ViavaiApplicationTests {

    @Test
    void ilContestoDiSpringSiCarica() {
        // il test fallisce da solo se Spring non riesce ad avviarsi
    }
}