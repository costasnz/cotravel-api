package pt.isec.pd.cotravel.dto;

import java.util.List;

public record ProposalListResponse(
        int batchNumber,
        String deadlockDiagnosis,
        List<ProposalResponse> proposals
) {
}
