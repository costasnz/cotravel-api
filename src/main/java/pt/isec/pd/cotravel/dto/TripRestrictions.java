package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record TripRestrictions(
        @Schema(example = "I have a car and can take 3 people. No seafood.") String tripRestrictions
) {
}
