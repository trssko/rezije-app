package ba.rezije.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ba.rezije.backend.model.Kategorija;

public interface KategorijaRepository extends JpaRepository<Kategorija, Long> {
}
