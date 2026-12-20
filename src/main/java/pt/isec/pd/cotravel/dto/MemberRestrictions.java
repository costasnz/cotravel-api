package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record MemberRestrictions(
        @Schema(example = "Vegetarian") String profile,
        String trip,
        @Schema(example = "No stairs today.") String notes
) {
}
