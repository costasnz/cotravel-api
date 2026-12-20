package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

public record AuthResponse(
        @Schema(example = "eyJhbGciOiJSUzI1Ni...") String token,
        Instant expiresAt,
        UserResponse user
) {
}
