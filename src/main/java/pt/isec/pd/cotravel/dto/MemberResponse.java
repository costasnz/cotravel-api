package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import pt.isec.pd.cotravel.entities.*;

public record MemberResponse(
        @Schema(example = "m-0002") String id,
        @Schema(example = "t-0001") String tripId,
        @Schema(example = "u-0002") String userId,
        @Schema(example = "rita_m") String username,
        @Schema(example = "Rita Marques") String displayName,
        TripRole role,
        MemberStatus status,
        Instant joinedAt
) {
}
