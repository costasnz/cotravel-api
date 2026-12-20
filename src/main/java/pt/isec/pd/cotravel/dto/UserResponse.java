package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

public record UserResponse(
        @Schema(example = "u-0001") String id,
        @Schema(example = "antonio_1234") String username,
        @Schema(example = "António Estarreja") String displayName,
        @Schema(example = "antonio@example.com") String email,
        @Schema(example = "Vegetarian, afraid of heights, max 20 € per activity") String generalRestrictions,
        Instant createdAt
) {
}
