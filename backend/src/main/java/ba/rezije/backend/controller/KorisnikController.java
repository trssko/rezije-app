package ba.rezije.backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ba.rezije.backend.dto.KorisnikResponse;
import ba.rezije.backend.repository.KorisnikRepository;

@RestController
@RequestMapping("/api/korisnici")
public class KorisnikController {

    private final KorisnikRepository korisnikRepository;

    public KorisnikController(KorisnikRepository korisnikRepository) {
        this.korisnikRepository = korisnikRepository;
    }

    @GetMapping
    public List<KorisnikResponse> listAll() {
        return korisnikRepository.findAll().stream()
                .map(k -> new KorisnikResponse(k.getId(), k.getEmail(), k.getIme(), k.getPrezime(), k.getSprat()))
                .toList();
    }
}
