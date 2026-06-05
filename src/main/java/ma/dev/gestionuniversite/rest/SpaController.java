package ma.dev.gestionuniversite.rest;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class SpaController {

    @RequestMapping(value = {
            "/",
            "/login",
            "/logout",
            "/admin/**",
            "/professeur/**",
            "/etudiant/**",
            "/profil/**",
            "/access-denied"
    })
    public String forwardToSvelte() {
        return "forward:/index.html";
    }
}
