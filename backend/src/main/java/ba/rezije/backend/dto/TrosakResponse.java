package ba.rezije.backend.dto;

import java.math.BigDecimal;

public record TrosakResponse(
        Long id,
        Long kategorijaId,
        String kategorijaNaziv,
        Long kreiraoKorisnikId,
        Long dugujeKorisnikId,
        BigDecimal iznos,
        Short mjesec,
        Short godina,
        boolean placeno) {
}
