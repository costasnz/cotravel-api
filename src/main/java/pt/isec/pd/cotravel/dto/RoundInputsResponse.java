package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record RoundInputsResponse(
        @Schema(example = "1") int roundNumber,
        StartingLocation startingLocation,
        @Schema(example = "Baixa do Porto") String tripReferenceLocation,
        @Schema(example = "4") int participants,
        List<MemberRestrictions> restrictions,
        List<String> rejectedTitles
) {
}
