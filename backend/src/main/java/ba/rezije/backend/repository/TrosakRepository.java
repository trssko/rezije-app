package ba.rezije.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ba.rezije.backend.model.Trosak;

public interface TrosakRepository extends JpaRepository<Trosak, Long> {

    List<Trosak> findByDugujeKorisnikIdOrderByGodinaDescMjesecDesc(Long dugujeKorisnikId);

    List<Trosak> findByKreiraoKorisnikIdOrderByGodinaDescMjesecDesc(Long kreiraoKorisnikId);
}
