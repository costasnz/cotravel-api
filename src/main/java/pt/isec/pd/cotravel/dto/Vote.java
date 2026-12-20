package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pt.isec.pd.cotravel.entities.*;

public record Vote(
        @Schema(example = "p-0001") String proposalId,
        VoteValue vote
) {
}
