package hr.radovan.spring.servis;

import hr.radovan.spring.model.Korisnik;

import java.util.List;
import java.util.Optional;

public interface KorisnikServis {

    List<Korisnik> dohvatiSve();

    Optional<Korisnik> dohvati(Long id);

    Korisnik spremi(Korisnik korisnik);

    Korisnik azuriraj(Long id, Korisnik izmjene);

    void obrisi(Long id);

    Boolean postojiLiUsername(String username);
}
