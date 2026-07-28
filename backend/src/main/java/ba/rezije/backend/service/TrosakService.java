package ba.rezije.backend.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import ba.rezije.backend.dto.NoviTrosakRequest;
import ba.rezije.backend.dto.TrosakListResponse;
import ba.rezije.backend.dto.TrosakResponse;
import ba.rezije.backend.model.Kategorija;
import ba.rezije.backend.model.Korisnik;
import ba.rezije.backend.model.Notifikacija;
import ba.rezije.backend.model.Trosak;
import ba.rezije.backend.repository.KategorijaRepository;
import ba.rezije.backend.repository.KorisnikRepository;
import ba.rezije.backend.repository.NotifikacijaRepository;
import ba.rezije.backend.repository.TrosakRepository;

@Service
public class TrosakService {

    private final TrosakRepository trosakRepository;
    private final KategorijaRepository kategorijaRepository;
    private final KorisnikRepository korisnikRepository;
    private final NotifikacijaRepository notifikacijaRepository;

    public TrosakService(
            TrosakRepository trosakRepository,
            KategorijaRepository kategorijaRepository,
            KorisnikRepository korisnikRepository,
            NotifikacijaRepository notifikacijaRepository) {
        this.trosakRepository = trosakRepository;
        this.kategorijaRepository = kategorijaRepository;
        this.korisnikRepository = korisnikRepository;
        this.notifikacijaRepository = notifikacijaRepository;
    }

    @Transactional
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

        Notifikacija notifikacija = new Notifikacija();
        notifikacija.setPosiljalac(kreirao);
        notifikacija.setPrimalac(duguje);
        notifikacija.setTrosak(trosak);
        notifikacija.setPoruka(request.poruka());
        notifikacija.setProcitano(false);
        notifikacija.setCreatedAt(LocalDateTime.now());
        notifikacijaRepository.save(notifikacija);

        return toResponse(trosak);
    }

    @Transactional
    public TrosakResponse oznaciPlaceno(Long korisnikId, Long trosakId) {
        Trosak trosak = trosakRepository.findById(trosakId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trošak ne postoji."));

        if (!trosak.getDugujeKorisnik().getId().equals(korisnikId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Samo osoba koja duguje može označiti plaćeno.");
        }

        trosak.setPlaceno(true);
        trosak = trosakRepository.save(trosak);
        return toResponse(trosak);
    }

    @Transactional(readOnly = true)
    public TrosakListResponse listaZaKorisnika(Long korisnikId) {
        List<TrosakResponse> dugujem = trosakRepository.findByDugujeKorisnikIdOrderByGodinaDescMjesecDesc(korisnikId)
                .stream()
                .map(this::toResponse)
                .toList();

        List<TrosakResponse> dugujuMi = trosakRepository.findByKreiraoKorisnikIdOrderByGodinaDescMjesecDesc(korisnikId)
                .stream()
                .map(this::toResponse)
                .toList();

        return new TrosakListResponse(dugujem, dugujuMi);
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
