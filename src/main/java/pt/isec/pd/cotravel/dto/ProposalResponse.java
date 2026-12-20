package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pt.isec.pd.cotravel.entities.*;
import java.math.BigDecimal;

public record ProposalResponse(
        @Schema(example = "p-0001") String id,
        @Schema(example = "r-0001") String roundId,
        @Schema(example = "1") int batchNumber,
        String title,
        String description,
        BigDecimal estimatedCostPerPerson,
        Integer travelTimeMinutes,
        String transportMode,
        String justification,
        ProposalStatus status,
        @Schema(description = "null until the round is consolidated") VoteResult result
) {
}
