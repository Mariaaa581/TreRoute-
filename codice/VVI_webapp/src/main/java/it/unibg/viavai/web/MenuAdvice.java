package it.unibg.viavai.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Dà a tutte le pagine le informazioni che servono al menu in cima (menu.jspf, requisito GUI.2). */
@ControllerAdvice
public class MenuAdvice {

    /**
     * Dice al menu se ha fatto l'accesso un conducente: in quel caso mostra i veicoli, altrimenti le
     * prenotazioni del passeggero.
     *
     * @param request la richiesta della pagina
     * @return true se ha fatto l'accesso un conducente
     */
    @ModelAttribute("menuConducente")
    public boolean isDriver(HttpServletRequest request) {
        return request.isUserInRole("DRIVER");
    }
}