package ba.rezije.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ba.rezije.backend.model.Notifikacija;

public interface NotifikacijaRepository extends JpaRepository<Notifikacija, Long> {

    List<Notifikacija> findByPrimalacIdOrderByCreatedAtDesc(Long primalacId);

    List<Notifikacija> findByPosiljalacIdOrderByCreatedAtDesc(Long posiljalacId);
}
