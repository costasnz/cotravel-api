package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record RegisterRequest(
        @Schema(example = "antonio_1234") String username,
        @Schema(example = "António Estarreja") String displayName,
        @Schema(example = "antonio@example.com") String email,
        @Schema(example = "Segura#2026") String password,
        @Schema(example = "Vegetarian, max 20 € per activity") String generalRestrictions
) {
}
