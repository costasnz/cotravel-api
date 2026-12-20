package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.isec.pd.cotravel.entities.RoundNote;

import java.util.List;
import java.util.Optional;

public interface RoundNoteRepository extends JpaRepository<RoundNote, String> {
    Optional<RoundNote> findByRoundIdAndMemberId(String roundId, String memberId);
    List<RoundNote> findByRoundId(String roundId);
    long countByRoundId(String roundId);
    void deleteByRoundIdAndMemberId(String roundId, String memberId);
}
