package ba.rezije.backend.dto;

public record KorisnikResponse(
        Long id,
        String email,
        String ime,
        String prezime,
        String sprat) {
}
