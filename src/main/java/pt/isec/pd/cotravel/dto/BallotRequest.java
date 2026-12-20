package pt.isec.pd.cotravel.dto;

import java.util.List;

public record BallotRequest(
        Boolean ready,
        List<Vote> votes
) {
}
