package it.unibg.viavai.web;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controller della pagina di registrazione (indirizzo "/registrazione", requisiti FUN.1 e FUN.2):
 * il visitatore scrive nome, cognome, email e password e sceglie il ruolo, conducente o passeggero.
 * Se i dati sono giusti l'utente viene registrato con la password cifrata (NFR.4) e la pagina porta
 * all'accesso. Se no, la pagina si mostra di nuovo con i messaggi di errore.
 */
@Controller
public class RegistrationController {

    /** Valore della form per il ruolo di conducente. */
    private static final String DRIVER = "driver";

    /** Valore della form per il ruolo di passeggero. */
    private static final String PASSENGER = "passenger";

    /** Lunghezza minima della password, in caratteri. */
    private static final int MIN_PASSWORD_LENGTH = 8;

    /** Lunghezza massima della password, in byte: BCrypt non guarda oltre il 72° byte. */
    private static final int MAX_PASSWORD_BYTES = 72;

    /** Un'email ha qualcosa prima e dopo la chiocciola, e un punto nella parte dopo la chiocciola. */
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Crea il controller.
     *
     * @param userService il servizio che registra gli utenti
     * @param passwordEncoder il cifratore delle password
     */
    public RegistrationController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Mostra la pagina di registrazione, con la form vuota.
     *
     * @param model dati che la pagina JSP può leggere
     * @return il nome della pagina: "registrazione" diventa /WEB-INF/jsp/registrazione.jsp
     */
    @GetMapping("/registrazione")
    public String showForm(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "registrazione";
    }

    /**
     * Controlla i dati della form e registra l'utente. Se i dati non vanno bene, o se l'email è già usata,
     * mostra di nuovo la pagina con l'elenco degli errori (attributo "errors") e con i dati scritti,
     * tranne la password.
     *
     * @param form i dati scritti dal visitatore
     * @param model dati che la pagina JSP può leggere
     * @return la pagina di registrazione se ci sono errori, altrimenti il passaggio alla pagina di accesso
     */
    @PostMapping("/registrazione")
    public String register(@ModelAttribute("form") RegistrationForm form, Model model) {
        List<String> errors = validate(form);
        if (errors.isEmpty()) {
            try {
                userService.register(newUser(form), roleOf(form));
                return "redirect:/login?registered";
            } catch (IllegalArgumentException e) {
                // dopo i controlli di validate() UserService rifiuta solo un'email già usata
                errors.add("Questa email è già usata da un altro utente.");
            }
        }
        form.setPassword("");
        model.addAttribute("errors", errors);
        return "registrazione";
    }

    private List<String> validate(RegistrationForm form) {
        List<String> errors = new ArrayList<>();
        if (isBlank(form.getFirstName())) {
            errors.add("Scrivi il nome.");
        }
        if (isBlank(form.getLastName())) {
            errors.add("Scrivi il cognome.");
        }
        if (isBlank(form.getEmail()) || !EMAIL.matcher(form.getEmail().trim()).matches()) {
            errors.add("Scrivi un'email valida, per esempio nome@example.com.");
        }
        if (!isPasswordValid(form.getPassword())) {
            errors.add("La password deve avere da " + MIN_PASSWORD_LENGTH + " a " + MAX_PASSWORD_BYTES
                    + " caratteri.");
        }
        if (!DRIVER.equals(form.getRole()) && !PASSENGER.equals(form.getRole())) {
            errors.add("Scegli il ruolo: conducente o passeggero.");
        }
        return errors;
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static boolean isPasswordValid(String password) {
        return password != null
                && password.length() >= MIN_PASSWORD_LENGTH
                && password.getBytes(StandardCharsets.UTF_8).length <= MAX_PASSWORD_BYTES;
    }

    private User newUser(RegistrationForm form) {
        return new User(form.getFirstName().trim(), form.getLastName().trim(), form.getEmail().trim(),
                passwordEncoder.encode(form.getPassword()));
    }

    private static Role roleOf(RegistrationForm form) {
        return DRIVER.equals(form.getRole()) ? new DriverRole() : new PassengerRole();
    }
}