package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.isec.pd.cotravel.entities.MemberStatus;
import pt.isec.pd.cotravel.entities.TripMember;

import java.util.List;
import java.util.Optional;

public interface TripMemberRepository extends JpaRepository<TripMember, String> {
    Optional<TripMember> findByTripIdAndUserId(String tripId, String userId);
    List<TripMember> findByTripIdAndStatusOrderByJoinedAtAsc(String tripId, MemberStatus status);
    long countByTripIdAndStatus(String tripId, MemberStatus status);
    boolean existsByTripIdAndUserIdAndStatus(String tripId, String userId, MemberStatus status);
}
