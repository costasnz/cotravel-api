package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record InvitationRequest(
        @Schema(example = "rita_m") String username
) {
}
