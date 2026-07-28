package ba.rezije.backend.dto;

import java.util.List;

public record TrosakListResponse(
        List<TrosakResponse> dugujem,
        List<TrosakResponse> dugujuMi) {
}
