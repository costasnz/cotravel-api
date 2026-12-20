package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

public record RoundNoteResponse(
        @Schema(example = "n-0001") String id,
        @Schema(example = "r-0001") String roundId,
        String contextualNotes,
        boolean applyProfileRestrictions,
        boolean applyTripRestrictions,
        Instant submittedAt
) {
}
