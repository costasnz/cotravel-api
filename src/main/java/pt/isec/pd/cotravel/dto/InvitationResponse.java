package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import pt.isec.pd.cotravel.entities.*;

public record InvitationResponse(
        @Schema(example = "i-0001") String id,
        @Schema(example = "t-0001") String tripId,
        @Schema(example = "Weekend in Porto") String tripTitle,
        @Schema(example = "antonio_1234") String invitedBy,
        @Schema(example = "rita_m") String inviteeUsername,
        InvitationStatus status,
        Instant createdAt
) {
}
