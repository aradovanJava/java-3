package hr.radovan.spring.web;

import hr.radovan.spring.model.Korisnik;
import hr.radovan.spring.servis.KorisnikServis;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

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
public class KorisnikController {

    private final KorisnikServis servis;

    public KorisnikController(KorisnikServis servis) {
        this.servis = servis;
    }

    @GetMapping
    public String popis(Model model) {
        model.addAttribute("korisnici", servis.dohvatiSve());
        return "korisnici";
    }

    @GetMapping("/novi")
    public String obrazacNovi(Model model) {
        model.addAttribute("korisnik", new Korisnik());
        return "dodaj";
    }

    @PostMapping
    public String spremi(@ModelAttribute Korisnik korisnik) {
        servis.spremi(korisnik);
        return "redirect:/korisnici";
    }

    @GetMapping("/{id}/uredi")
    public String obrazacUredi(@PathVariable("id") Long id, Model model) {
        Korisnik k = servis.dohvati(id).orElseThrow();
        model.addAttribute("korisnik", k);
        return "uredi";
    }

    @PutMapping("/{id}")
    public String azuriraj(@PathVariable("id") Long id, @ModelAttribute Korisnik korisnik) {
        servis.azuriraj(id, korisnik);
        return "redirect:/korisnici";
    }

    @DeleteMapping("/{id}")
    public String obrisi(@PathVariable("id") Long id) {
        servis.obrisi(id);
        return "redirect:/korisnici";
    }
}
