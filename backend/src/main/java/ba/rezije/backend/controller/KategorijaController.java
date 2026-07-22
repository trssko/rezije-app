package ba.rezije.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ba.rezije.backend.dto.KategorijaResponse;
import ba.rezije.backend.repository.KategorijaRepository;

@RestController
@RequestMapping("/api/kategorije")
public class KategorijaController {

    private final KategorijaRepository kategorijaRepository;

    public KategorijaController(KategorijaRepository kategorijaRepository) {
        this.kategorijaRepository = kategorijaRepository;
    }

    @GetMapping
    public List<KategorijaResponse> listAll() {
        return kategorijaRepository.findAll().stream()
                .map(k -> new KategorijaResponse(k.getId(), k.getNaziv()))
                .toList();
    }
}
