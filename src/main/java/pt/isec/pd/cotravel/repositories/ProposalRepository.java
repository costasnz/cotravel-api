package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.isec.pd.cotravel.entities.Proposal;
import pt.isec.pd.cotravel.entities.ProposalStatus;

import java.util.List;
import java.util.Optional;

public interface ProposalRepository extends JpaRepository<Proposal, String> {
    List<Proposal> findByRoundIdOrderByBatchNumberAsc(String roundId);
    List<Proposal> findByRoundIdAndBatchNumber(String roundId, int batchNumber);
    List<Proposal> findByRoundIdAndStatus(String roundId, ProposalStatus status);
    /** A vencedora da ronda (winnerProposalId). */
    Optional<Proposal> findFirstByRoundIdAndStatus(String roundId, ProposalStatus status);
    /** Leva atual = maior batchNumber (null se ainda não há propostas). */
    Optional<Proposal> findFirstByRoundIdOrderByBatchNumberDesc(String roundId);
}
