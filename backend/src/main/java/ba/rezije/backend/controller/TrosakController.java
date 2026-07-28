package ba.rezije.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ba.rezije.backend.dto.NoviTrosakRequest;
import ba.rezije.backend.dto.TrosakListResponse;
import ba.rezije.backend.dto.TrosakResponse;
import ba.rezije.backend.security.CurrentKorisnik;
import ba.rezije.backend.service.TrosakService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/troskovi")
public class TrosakController {

    private final TrosakService trosakService;
    private final CurrentKorisnik currentKorisnik;

    public TrosakController(TrosakService trosakService, CurrentKorisnik currentKorisnik) {
        this.trosakService = trosakService;
        this.currentKorisnik = currentKorisnik;
    }

    @PostMapping
    public TrosakResponse kreiraj(@Valid @RequestBody NoviTrosakRequest request) {
        return trosakService.kreiraj(currentKorisnik.id(), request);
    }

    @GetMapping
    public TrosakListResponse lista() {
        return trosakService.listaZaKorisnika(currentKorisnik.id());
    }

    @PatchMapping("/{id}")
    public TrosakResponse oznaciPlaceno(@PathVariable Long id) {
        return trosakService.oznaciPlaceno(currentKorisnik.id(), id);
    }
}
