package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ConsolidateRequest(
        @Schema(example = "3") Long version
) {
}
