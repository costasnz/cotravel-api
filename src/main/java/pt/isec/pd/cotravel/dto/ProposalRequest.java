package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record ProposalRequest(
        @Schema(example = "Crystal Palace Gardens and terrace") String title,
        @Schema(example = "Flat walk, then a cheap lunch.") String description,
        @Schema(example = "12.5") BigDecimal estimatedCostPerPerson,
        @Schema(example = "10") Integer travelTimeMinutes,
        @Schema(example = "Bus / short walk") String transportMode,
        @Schema(example = "Fits the lowest budget and has no stairs.") String justification
) {
}
