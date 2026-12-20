package pt.isec.pd.cotravel.dto;

import java.util.List;

public record InvitationListResponse(
        List<InvitationResponse> invitations
) {
}
