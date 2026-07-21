package ba.rezije.backend.dto;

public record AuthResponse(
        String token,
        Long korisnikId,
        String ime) {
}
