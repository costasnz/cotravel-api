package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import pt.isec.pd.cotravel.entities.*;

public record RoundResponse(
        @Schema(example = "r-0001") String id,
        @Schema(example = "t-0001") String tripId,
        @Schema(example = "1") int roundNumber,
        RoundStatus status,
        StartingLocationType startingLocationType,
        @Schema(example = "41.1456,-8.6110") String startingLocationValue,
        @Schema(example = "4") int memberCount,
        @Schema(example = "4") int notesSubmittedCount,
        @Schema(example = "2") int readyCount,
        String deadlockDiagnosis,
        String winnerProposalId,
        @Schema(example = "3") long version,
        Instant createdAt
) {
}
