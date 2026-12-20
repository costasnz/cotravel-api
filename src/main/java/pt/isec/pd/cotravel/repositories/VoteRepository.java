package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.isec.pd.cotravel.entities.Vote;
import pt.isec.pd.cotravel.entities.VoteValue;

public interface VoteRepository extends JpaRepository<Vote, String> {
    /** Contagem do resultado de uma proposta (approve/reject/abstain). */
    long countByProposalIdAndValue(String proposalId, VoteValue value);
}
