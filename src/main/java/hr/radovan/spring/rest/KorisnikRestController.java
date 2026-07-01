package hr.radovan.spring.rest;

import hr.radovan.spring.model.Korisnik;
import hr.radovan.spring.servis.KorisnikServis;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST API — vraća JSON (Jackson). Zaštićeno JWT-om (osim /api/login, /api/refresh).
 *
 * GET    /api/korisnici
 * GET    /api/korisnici/{id}
 * POST   /api/korisnici        201 Created
 * PUT    /api/korisnici/{id}
 * DELETE /api/korisnici/{id}   204 No Content
 */
@RestController
@RequestMapping("/api/korisnici")
public class KorisnikRestController {

    private final KorisnikServis servis;

    public KorisnikRestController(KorisnikServis servis) {
        this.servis = servis;
    }

    @GetMapping
    public List<Korisnik> svi() {
        return servis.dohvatiSve();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Korisnik> jedan(@PathVariable("id") Long id) {
        return servis.dohvati(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Korisnik> dodaj(@RequestBody Korisnik korisnik) {
        Korisnik spremljen = servis.spremi(korisnik);
        return ResponseEntity
                .created(URI.create("/api/korisnici/" + spremljen.getId()))
                .body(spremljen);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Korisnik> azuriraj(@PathVariable("id") Long id, @RequestBody Korisnik korisnik) {
        return ResponseEntity.ok(servis.azuriraj(id, korisnik));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void obrisi(@PathVariable("id") Long id) {
        servis.obrisi(id);
    }
}
