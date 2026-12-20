package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(example = "antonio@example.com") String email,
        @Schema(example = "Segura#2026") String password
) {
}
