package it.unibg.viavai.web;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controller della pagina «I miei veicoli» (indirizzo "/veicoli", requisiti FUN.4 e GUI.13): il conducente
 * registra un veicolo (modello, targa e posti) e vede l'elenco dei suoi veicoli. La pagina è solo per i
 * conducenti che hanno fatto l'accesso (la regola è in SecurityConfig) e ognuno vede solo i suoi veicoli.
 * Se i dati non vanno bene, la pagina si mostra di nuovo con i messaggi di errore, nella lingua scelta, e con
 * quello che era già scritto (GUI.6).
 */
@Controller
public class VehicleController {

    /** Posti minimi, compreso il conducente: come in {@link Vehicle}. */
    private static final int MIN_SEATS = 2;

    /** Posti massimi, compreso il conducente: un'autovettura ne ha al massimo 9. */
    private static final int MAX_SEATS = 9;

    /** Lunghezza massima del modello, in caratteri. */
    private static final int MAX_MODEL_LENGTH = 50;

    /** Lunghezza massima della targa, in caratteri, senza gli spazi. */
    private static final int MAX_PLATE_LENGTH = 10;

    private final UserService userService;
    private final MessageSource messageSource;

    /**
     * Crea il controller.
     *
     * @param userService il servizio che conosce gli utenti e i loro veicoli
     * @param messageSource i testi dei messaggi di errore, in italiano e in inglese
     */
    public VehicleController(UserService userService, MessageSource messageSource) {
        this.userService = userService;
        this.messageSource = messageSource;
    }

    /**
     * Mostra i veicoli del conducente e la form vuota.
     *
     * @param model dati che la pagina JSP può leggere
     * @param principal chi ha fatto l'accesso
     * @return il nome della pagina: "veicoli" diventa /WEB-INF/jsp/veicoli.jsp
     */
    @GetMapping("/veicoli")
    public String showVehicles(Model model, Principal principal) {
        model.addAttribute("form", new VehicleForm());
        model.addAttribute("vehicles", driverOf(principal).getVehicles());
        return "veicoli";
    }

    /**
     * Controlla i dati della form e aggiunge il veicolo a chi ha fatto l'accesso. Se è tutto giusto si torna
     * alla pagina con un indirizzo nuovo, così ricaricandola il veicolo non viene aggiunto un'altra volta.
     *
     * @param form i dati scritti nella pagina
     * @param model dati che la pagina JSP può leggere
     * @param principal chi ha fatto l'accesso
     * @param locale la lingua scelta
     * @return la pagina con gli errori, oppure il ritorno alla pagina con l'avviso di veicolo aggiunto
     */
    @PostMapping("/veicoli")
    public String addVehicle(@ModelAttribute("form") VehicleForm form, Model model, Principal principal,
            Locale locale) {
        DriverRole driver = driverOf(principal);
        String modelName = form.getModel().trim();
        String plate = form.getPlate().replaceAll("\\s", "").toUpperCase(Locale.ROOT);
        int seats = numberOf(form.getSeats());

        List<String> errors = new ArrayList<>();
        if (modelName.isEmpty() || modelName.length() > MAX_MODEL_LENGTH) {
            errors.add(text("veicoli.errore.modello", locale, MAX_MODEL_LENGTH));
        }
        if (plate.isEmpty() || plate.length() > MAX_PLATE_LENGTH) {
            errors.add(text("veicoli.errore.targa", locale, MAX_PLATE_LENGTH));
        }
        if (seats < MIN_SEATS || seats > MAX_SEATS) {
            errors.add(text("veicoli.errore.posti", locale, MIN_SEATS, MAX_SEATS));
        }
        if (errors.isEmpty()) {
            userService.addVehicle(driver, new Vehicle(modelName, plate, seats));
            return "redirect:/veicoli?added";
        }
        model.addAttribute("errors", errors);
        model.addAttribute("vehicles", driver.getVehicles());
        return "veicoli";
    }

    /** Il ruolo di chi ha fatto l'accesso: qui arrivano solo i conducenti (regola in SecurityConfig). */
    private DriverRole driverOf(Principal principal) {
        return (DriverRole) userService.findByEmail(principal.getName()).getRole();
    }

    /** Il numero scritto, oppure 0 se il testo non è un numero intero. */
    private static int numberOf(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String text(String key, Locale locale, Object... arguments) {
        return messageSource.getMessage(key, arguments, locale);
    }
}