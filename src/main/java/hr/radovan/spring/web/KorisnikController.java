package hr.radovan.spring.web;

import hr.radovan.spring.model.Korisnik;
import hr.radovan.spring.servis.KorisnikServis;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * Web controller — vraća Thymeleaf poglede (preglednik).
 *
 * GET    /korisnici            popis
 * GET    /korisnici/novi       prazan obrazac
 * POST   /korisnici            spremi novi (PRG redirect)
 * GET    /korisnici/{id}/uredi obrazac s podacima
 * PUT    /korisnici/{id}       ažuriraj (HTML forma + _method=put)
 * DELETE /korisnici/{id}       obriši (HTML forma + _method=delete)
 */
@Controller
@RequestMapping("/korisnici")
@SessionAttributes({"greska"})
public class KorisnikController {

    private final KorisnikServis servis;

    public KorisnikController(KorisnikServis servis) {
        this.servis = servis;
    }

    @GetMapping
    public String popis(Model model, HttpSession session) {
        model.addAttribute("korisnici", servis.dohvatiSve());
        return "korisnici";
    }

    @GetMapping("/novi")
    public String obrazacNovi(Model model) {
        model.addAttribute("korisnik", new Korisnik());
        return "dodaj";
    }

    @PostMapping
    public String spremi(@ModelAttribute @Valid Korisnik korisnik, BindingResult bindingResult) {

        if(bindingResult.hasErrors()) {
            return "dodaj";
        }

        if(servis.postojiLiUsername(korisnik.getUsername())) {
            bindingResult.addError(new FieldError("korisnik", "username", "Odabrani username već postoji!"));
            return "dodaj";
        }

        servis.spremi(korisnik);
        return "redirect:/korisnici";
    }

    private String dohvatiUsernamePrijavljenogKorisnika() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    @GetMapping("/{id}/uredi")
    public String obrazacUredi(@PathVariable("id") Long id, Model model) {

        String username = dohvatiUsernamePrijavljenogKorisnika();

        Optional<Korisnik> spremljeniKorisnik = servis.dohvati(id);

        if(spremljeniKorisnik.isPresent()
                && spremljeniKorisnik.get().getUsername().equals(username))
        {
            Korisnik k = servis.dohvati(id).orElseThrow();
            model.addAttribute("korisnik", k);
            return "uredi";
        }
        else {
            model.addAttribute("greska", "true");
            return "redirect:/korisnici";
        }
    }

    @PutMapping("/{id}")
    public String azuriraj(@PathVariable("id") Long id,
                           @ModelAttribute Korisnik korisnik,
                           Model model,
                           HttpServletRequest req) {

        // Source - https://stackoverflow.com/a/12428385
        // Posted by Fritz, modified by community. See post 'Timeline' for change history
        // Retrieved 2026-07-01, License - CC BY-SA 3.0

        String username = dohvatiUsernamePrijavljenogKorisnika();

        Optional<Korisnik> spremljeniKorisnik = servis.dohvati(id);

        if(spremljeniKorisnik.isPresent()
                && spremljeniKorisnik.get().getUsername().equals(username))
        {
            servis.azuriraj(id, korisnik);
            model.addAttribute("greska", "false");
            return "redirect:/korisnici";
        }
        else {
            model.addAttribute("greska", "true");
            return "redirect:/korisnici";
        }
    }

    @DeleteMapping("/{id}")
    public String obrisi(@PathVariable("id") Long id) {
        servis.obrisi(id);
        return "redirect:/korisnici";
    }
}
