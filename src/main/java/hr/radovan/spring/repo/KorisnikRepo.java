package hr.radovan.spring.repo;

import hr.radovan.spring.model.Korisnik;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Repozitorij — Spring Data JPA automatski generira implementaciju.
 * Dobivamo gotove metode: findAll, findById, save, deleteById...
 */
public interface KorisnikRepo extends JpaRepository<Korisnik, Long> {

    /** Vlastiti upit po konvenciji imena metode. */
    List<Korisnik> findByGradIgnoreCase(String grad);

    Optional<Korisnik> findByUsername(String username);
}
