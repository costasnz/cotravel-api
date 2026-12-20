package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.isec.pd.cotravel.entities.Ballot;

import java.util.Optional;

public interface BallotRepository extends JpaRepository<Ballot, String> {
    Optional<Ballot> findByRoundIdAndMemberIdAndBatchNumber(String roundId, String memberId, int batchNumber);
    long countByRoundIdAndBatchNumberAndReadyTrue(String roundId, int batchNumber);
    void deleteByRoundIdAndMemberId(String roundId, String memberId);
}
