package ba.rezije.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ba.rezije.backend.model.Korisnik;

public interface KorisnikRepository extends JpaRepository<Korisnik, Long> {

    Optional<Korisnik> findByEmail(String email);
}
