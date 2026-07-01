package hr.radovan.spring.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Prikaz vlastitog login ekrana (Thymeleaf). Samu prijavu obrađuje
 * Spring Security (POST /login), ne ovaj controller.
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /** Korijen preusmjeri na popis korisnika. */
    @GetMapping("/")
    public String pocetna() {
        return "redirect:/korisnici";
    }
}
