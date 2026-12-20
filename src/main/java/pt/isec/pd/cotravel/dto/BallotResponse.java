package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

public record BallotResponse(
        @Schema(example = "r-0001") String roundId,
        @Schema(example = "1") int batchNumber,
        boolean ready,
        List<Vote> votes,
        Instant updatedAt
) {
}
