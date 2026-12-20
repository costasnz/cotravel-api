package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pt.isec.pd.cotravel.entities.*;

public record StartRoundRequest(
        StartingLocationType startingLocationType,
        @Schema(example = "41.1456,-8.6110") String startingLocationValue
) {
}
