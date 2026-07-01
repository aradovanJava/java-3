package hr.radovan.spring.servis;

import hr.radovan.spring.model.Korisnik;
import hr.radovan.spring.repo.KorisnikRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Poslovni sloj — koristi repozitorij. Transakcije preko @Transactional.
 */
@Service
@Transactional
public class KorisnikServisImpl implements KorisnikServis {

    private final KorisnikRepo repo;

    public KorisnikServisImpl(KorisnikRepo repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Korisnik> dohvatiSve() {
        return repo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Korisnik> dohvati(Long id) {
        return repo.findById(id);
    }

    @Override
    public Korisnik spremi(Korisnik korisnik) {
        korisnik.setId(null); // novi zapis
        return repo.save(korisnik);
    }

    @Override
    public Korisnik azuriraj(Long id, Korisnik izmjene) {
        Korisnik k = repo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Korisnik nije pronađen: " + id));
        k.setIme(izmjene.getIme());
        k.setEmail(izmjene.getEmail());
        k.setGrad(izmjene.getGrad());
        return repo.save(k);
    }

    @Override
    public void obrisi(Long id) {
        repo.deleteById(id);
    }

    @Override
    public Boolean postojiLiUsername(String username) {
        return repo.findByUsername(username).isPresent();
    }
}
