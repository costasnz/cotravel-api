package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ErrorResponse(
        @Schema(example = "409") int status,
        @Schema(example = "The username or the e-mail is already in use.") String message
) {
}
