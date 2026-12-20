package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.isec.pd.cotravel.entities.Round;
import pt.isec.pd.cotravel.entities.RoundStatus;

import java.util.Collection;
import java.util.Optional;

public interface RoundRepository extends JpaRepository<Round, String> {
    /** Ronda ativa: status em (COLLECTING_NOTES, OPEN_VOTING). */
    Optional<Round> findFirstByTripIdAndStatusIn(String tripId, Collection<RoundStatus> statuses);
    Optional<Round> findByIdAndTripId(String id, String tripId);
    /** Para calcular o próximo roundNumber. */
    long countByTripId(String tripId);
}
