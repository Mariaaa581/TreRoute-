package it.unibg.viavai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto di partenza dell'applicazione web di Viavai: il metodo main avvia Spring Boot.
 */
@SpringBootApplication
public class ViavaiApplication {

    /**
     * Avvia l'applicazione.
     *
     * @param args argomenti della riga di comando
     */
    public static void main(String[] args) {
        SpringApplication.run(ViavaiApplication.class, args);
    }
}