package it.unibg.viavai.web;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller della pagina iniziale (indirizzo "/").
 */
@Controller
public class HomeController {

    /**
     * Prepara i dati della pagina iniziale e sceglie quale pagina JSP mostrare.
     * Se chi guarda ha fatto l'accesso, la pagina mostra la sua email e il pulsante per uscire;
     * se no, mostra i collegamenti alla registrazione e all'accesso (GUI.3).
     *
     * @param model dati che la pagina JSP può leggere
     * @param principal chi ha fatto l'accesso, oppure null se chi guarda è un visitatore
     * @param request la richiesta, per sapere se chi guarda è un conducente
     * @return il nome della pagina: "index" diventa /WEB-INF/jsp/index.jsp
     */
    @GetMapping("/")
    public String home(Model model, Principal principal, HttpServletRequest request) {
        model.addAttribute("nome", "Viavai");
        model.addAttribute("utente", principal == null ? null : principal.getName());
        // ai conducenti la pagina mostra anche il collegamento ai loro veicoli (GUI.13)
        model.addAttribute("conducente", request.isUserInRole("DRIVER"));
        return "index";
    }
}