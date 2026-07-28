package ba.rezije.backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record NoviTrosakRequest(
        @NotNull Long kategorijaId,
        @NotNull @Positive BigDecimal iznos,
        @NotNull @Min(1) @Max(12) Short mjesec,
        @NotNull Short godina,
        @NotNull Long dugujeKorisnikId,
        @Size(max = 500) String poruka) {
}
