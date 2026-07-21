package ba.rezije.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6) String lozinka,
        @NotBlank String ime,
        @NotBlank String prezime,
        String sprat) {
}
