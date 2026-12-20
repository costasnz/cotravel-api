package pt.isec.pd.cotravel.dto;

import java.util.List;

public record TripListResponse(
        List<TripResponse> trips
) {
}
