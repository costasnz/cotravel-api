package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import pt.isec.pd.cotravel.entities.*;
import java.math.BigDecimal;

public record ItineraryItemResponse(
        @Schema(example = "a-0001") String id,
        @Schema(example = "t-0001") String tripId,
        @Schema(example = "p-0001") String proposalId,
        @Schema(example = "1") int roundNumber,
        String title,
        String description,
        BigDecimal estimatedCostPerPerson,
        ItineraryStatus status,
        Instant approvedAt,
        Instant completedAt,
        @Schema(example = "1") long version
) {
}
