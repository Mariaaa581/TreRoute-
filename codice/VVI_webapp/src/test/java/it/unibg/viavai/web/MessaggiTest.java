package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Prova i due file dei testi dell'interfaccia, messages.properties (italiano) e messages_en.properties
 * (inglese): requisito GUI.1. I file devono avere le stesse chiavi, nessun testo vuoto, solo caratteri ASCII
 * (le lettere accentate si scrivono con il codice, così vanno bene in qualsiasi editor) e gli apostrofi
 * doppi (ogni testo passa da MessageFormat). Si controlla anche che ogni testo chiesto dalle pagine JSP esista
 * in tutti e due i file: se ne mancasse uno, la pagina darebbe errore.
 */
class MessaggiTest {

    private static final String ITALIANO = "messages.properties";
    private static final String INGLESE = "messages_en.properties";

    /** Dove stanno le pagine JSP: i test girano nella cartella di VVI_webapp. */
    private static final Path PAGINE = Path.of("src/main/webapp/WEB-INF/jsp");

    /** Un testo chiesto da una pagina con il tag spring:message, per esempio code="home.esci". */
    private static final Pattern CHIAVE_NELLA_PAGINA =
            Pattern.compile("<spring:message\\s+code=[\"']([^\"']+)[\"']");

    /** Un apostrofo da solo: nei testi si scrive doppio, perché ogni testo passa da MessageFormat. */
    private static final Pattern APOSTROFO_SINGOLO = Pattern.compile("(?<!')'(?!')");

    private static byte[] byteDi(String file) throws IOException {
        try (InputStream flusso = MessaggiTest.class.getResourceAsStream("/" + file)) {
            assertNotNull(flusso, "manca il file " + file);
            return flusso.readAllBytes();
        }
    }

    private static Properties testiDi(String file) throws IOException {
        Properties testi = new Properties();
        try (InputStream flusso = MessaggiTest.class.getResourceAsStream("/" + file)) {
            assertNotNull(flusso, "manca il file " + file);
            testi.load(flusso);
        }
        return testi;
    }

    private static Set<String> chiaviUsateDalleNostrePagine() throws IOException {
        Set<String> chiavi = new TreeSet<>();
        try (Stream<Path> file = Files.list(PAGINE)) {
            for (Path pagina : file.toList()) {
                Matcher trovato = CHIAVE_NELLA_PAGINA.matcher(Files.readString(pagina, StandardCharsets.UTF_8));
                while (trovato.find()) {
                    chiavi.add(trovato.group(1));
                }
            }
        }
        return chiavi;
    }

    @Test
    void iDueFileHannoLeStesseChiavi() throws IOException {
        Set<String> chiaviItaliano = new TreeSet<>(testiDi(ITALIANO).stringPropertyNames());
        Set<String> chiaviInglese = new TreeSet<>(testiDi(INGLESE).stringPropertyNames());

        assertFalse(chiaviItaliano.isEmpty());
        assertEquals(chiaviItaliano, chiaviInglese);
    }

    @Test
    void nessunTestEVuoto() throws IOException {
        for (String file : new String[] {ITALIANO, INGLESE}) {
            Properties testi = testiDi(file);
            for (String chiave : testi.stringPropertyNames()) {
                assertFalse(testi.getProperty(chiave).isBlank(), "il testo " + chiave + " è vuoto in " + file);
            }
        }
    }

    @Test
    void iFileContengonoSoloCaratteriAscii() throws IOException {
        for (String file : new String[] {ITALIANO, INGLESE}) {
            for (byte carattere : byteDi(file)) {
                assertTrue(carattere >= 0, file + " ha una lettera accentata scritta direttamente: "
                        + "va scritta con il codice, per esempio \\u00e8");
            }
        }
    }

    @Test
    void gliApostrofiNeiTestiSonoDoppi() throws IOException {
        for (String file : new String[] {ITALIANO, INGLESE}) {
            Properties testi = testiDi(file);
            for (String chiave : testi.stringPropertyNames()) {
                assertFalse(APOSTROFO_SINGOLO.matcher(testi.getProperty(chiave)).find(),
                        "il testo " + chiave + " di " + file + " ha un apostrofo singolo: va scritto doppio");
            }
        }
    }

    @Test
    void ogniFileDichiaraLaSuaLingua() throws IOException {
        assertEquals("it", testiDi(ITALIANO).getProperty("lingua.codice"));
        assertEquals("en", testiDi(INGLESE).getProperty("lingua.codice"));
    }

    @Test
    void leChiaviChiesteDallePagineEsistonoInTuttiEDueIFile() throws IOException {
        Set<String> chiavi = chiaviUsateDalleNostrePagine();
        Properties italiano = testiDi(ITALIANO);
        Properties inglese = testiDi(INGLESE);

        assertTrue(chiavi.size() > 20,
                "le pagine dovrebbero chiedere più di 20 testi, ne ho trovati " + chiavi.size());
        for (String chiave : chiavi) {
            assertNotNull(italiano.getProperty(chiave), "in " + ITALIANO + " manca " + chiave);
            assertNotNull(inglese.getProperty(chiave), "in " + INGLESE + " manca " + chiave);
        }
    }
}