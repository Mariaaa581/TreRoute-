package it.unibg.viavai.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller della pagina di accesso (indirizzo "/login").
 */
@Controller
public class LoginController {

    /**
     * Mostra la pagina di accesso. Il controllo di email e password non è qui: lo fa Spring Security.
     *
     * @return il nome della pagina: "login" diventa /WEB-INF/jsp/login.jsp
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }
}