package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

public record TripRequest(
        @Schema(example = "Weekend in Porto") String title,
        @Schema(example = "Group trip after the semester deliveries.") String description,
        @Schema(example = "Baixa do Porto") String referenceLocation,
        @Schema(example = "2026-11-13") LocalDate startDate,
        @Schema(example = "2026-11-15") LocalDate endDate
) {
}
