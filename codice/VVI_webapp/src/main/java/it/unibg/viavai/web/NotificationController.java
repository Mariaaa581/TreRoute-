package it.unibg.viavai.web;

import it.unibg.viavai.booking.NotificationService;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import java.security.Principal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller della pagina «Le mie notifiche» (indirizzo "/notifiche", requisiti FUN.13 e GUI.11): chi ha
 * fatto l'accesso vede le sue notifiche, dalla più recente alla meno recente, nella lingua scelta (GUI.1).
 * La pagina richiede l'accesso (la regola è in SecurityConfig) e ognuno vede solo le sue notifiche (NFR.4).
 */
@Controller
public class NotificationController {

    /** Come si scrivono il giorno e l'ora di una notifica. */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final UserService userService;
    private final NotificationService notificationService;

    /**
     * Crea il controller.
     *
     * @param userService         il servizio che conosce gli utenti
     * @param notificationService il servizio che conserva le notifiche
     */
    public NotificationController(UserService userService, NotificationService notificationService) {
        this.userService = userService;
        this.notificationService = notificationService;
    }

    /**
     * Mostra le notifiche di chi ha fatto l'accesso.
     *
     * @param model     i dati per la pagina
     * @param principal chi ha fatto l'accesso
     * @param locale    la lingua scelta
     * @return il nome della pagina
     */
    @GetMapping("/notifiche")
    public String showNotifications(Model model, Principal principal, Locale locale) {
        User user = userService.findByEmail(principal.getName());
        List<Map<String, String>> rows = notificationService.getNotifications(user).stream()
                .map(n -> Map.of("time", TIME_FORMAT.format(n.getCreatedAt()), "text", n.getText(locale)))
                .toList();
        model.addAttribute("notifications", rows);
        return "notifiche";
    }
}