package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record JoinTripRequest(
        @Schema(example = "PRT-7KQ2") String inviteCode
) {
}
