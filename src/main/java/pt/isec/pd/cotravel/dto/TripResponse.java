package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import pt.isec.pd.cotravel.entities.*;
import java.time.LocalDate;

public record TripResponse(
        @Schema(example = "t-0001") String id,
        @Schema(example = "Weekend in Porto") String title,
        String description,
        @Schema(example = "Baixa do Porto") String referenceLocation,
        LocalDate startDate,
        LocalDate endDate,
        @Schema(example = "PRT-7KQ2") String inviteCode,
        TripRole myRole,
        @Schema(example = "4") int memberCount,
        Instant createdAt
) {
}
