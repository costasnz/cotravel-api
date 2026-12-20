package pt.isec.pd.cotravel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pt.isec.pd.cotravel.entities.*;

public record ItineraryStatusRequest(
        ItineraryStatus status,
        @Schema(example = "1") Long version
) {
}
