package pt.isec.pd.cotravel.dto;

import java.util.List;
import pt.isec.pd.cotravel.entities.*;

public record ProposalBatchResponse(
        RoundStatus roundStatus,
        int batchNumber,
        String deadlockDiagnosis,
        List<ProposalResponse> proposals
) {
}
