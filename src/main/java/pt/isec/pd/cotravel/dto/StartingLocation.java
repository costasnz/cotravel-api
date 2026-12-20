package pt.isec.pd.cotravel.dto;

import pt.isec.pd.cotravel.entities.*;

public record StartingLocation(
        StartingLocationType type,
        String value
) {
}
