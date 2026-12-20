package pt.isec.pd.cotravel.dto;

import java.util.List;

public record ItineraryListResponse(
        List<ItineraryItemResponse> activities
) {
}
