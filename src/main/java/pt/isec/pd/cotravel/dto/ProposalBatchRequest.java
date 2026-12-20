package pt.isec.pd.cotravel.dto;

import java.util.List;

public record ProposalBatchRequest(
        String deadlockDiagnosis,
        List<ProposalRequest> proposals
) {
}
