package pt.isec.pd.cotravel.dto;

import java.util.List;

public record MemberListResponse(
        List<MemberResponse> members
) {
}
