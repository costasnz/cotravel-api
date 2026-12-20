package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProfileRestrictions(
        @Schema(example = "Vegetarian, max 15 € per activity") String generalRestrictions
) {
}
