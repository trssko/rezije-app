package ba.rezije.backend.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ba.rezije.backend.dto.NoviTrosakRequest;
import ba.rezije.backend.dto.TrosakResponse;
import ba.rezije.backend.model.Kategorija;
import ba.rezije.backend.model.Korisnik;
import ba.rezije.backend.model.Trosak;
import ba.rezije.backend.repository.KategorijaRepository;
import ba.rezije.backend.repository.KorisnikRepository;
import ba.rezije.backend.repository.TrosakRepository;

@Service
public class TrosakService {

    private final TrosakRepository trosakRepository;
    private final KategorijaRepository kategorijaRepository;
    private final KorisnikRepository korisnikRepository;

    public TrosakService(
            TrosakRepository trosakRepository,
            KategorijaRepository kategorijaRepository,
            KorisnikRepository korisnikRepository) {
        this.trosakRepository = trosakRepository;
        this.kategorijaRepository = kategorijaRepository;
        this.korisnikRepository = korisnikRepository;
    }

    public TrosakResponse kreiraj(Long kreiraoKorisnikId, NoviTrosakRequest request) {
        if (kreiraoKorisnikId.equals(request.dugujeKorisnikId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ne možeš zadužiti samog sebe.");
        }

        Kategorija kategorija = kategorijaRepository.findById(request.kategorijaId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kategorija ne postoji."));

        Korisnik kreirao = korisnikRepository.findById(kreiraoKorisnikId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        Korisnik duguje = korisnikRepository.findById(request.dugujeKorisnikId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Korisnik ne postoji."));

        Trosak trosak = new Trosak();
        trosak.setKategorija(kategorija);
        trosak.setKreiraoKorisnik(kreirao);
        trosak.setDugujeKorisnik(duguje);
        trosak.setIznos(request.iznos());
        trosak.setMjesec(request.mjesec());
        trosak.setGodina(request.godina());
        trosak.setPlaceno(false);
        trosak.setCreatedAt(LocalDateTime.now());
        trosak = trosakRepository.save(trosak);

        return toResponse(trosak);
    }

    private TrosakResponse toResponse(Trosak trosak) {
        return new TrosakResponse(
                trosak.getId(),
                trosak.getKategorija().getId(),
                trosak.getKategorija().getNaziv(),
                trosak.getKreiraoKorisnik().getId(),
                trosak.getDugujeKorisnik().getId(),
                trosak.getIznos(),
                trosak.getMjesec(),
                trosak.getGodina(),
                trosak.isPlaceno());
    }
}
