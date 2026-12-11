package it.unibg.viavai.web;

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
     *
     * @param model dati che la pagina JSP può leggere
     * @return il nome della pagina: "index" diventa /WEB-INF/jsp/index.jsp
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("nome", "Viavai");
        return "index";
    }
}