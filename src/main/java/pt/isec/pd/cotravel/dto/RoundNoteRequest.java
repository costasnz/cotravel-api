package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record RoundNoteRequest(
        @Schema(example = "I slept badly, no stairs today.") String contextualNotes,
        @Schema(example = "true") Boolean applyProfileRestrictions,
        @Schema(example = "true") Boolean applyTripRestrictions
) {
}
