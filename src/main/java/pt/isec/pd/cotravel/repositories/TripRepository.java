package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pt.isec.pd.cotravel.entities.Trip;

import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, String> {
    Optional<Trip> findByInviteCode(String inviteCode);
    boolean existsByInviteCode(String inviteCode);

    /** Viagens em que o utilizador é membro ativo, mais recentes primeiro (GET /trips). */
    @Query("select m.trip from TripMember m where m.user.id = :userId " +
           "and m.status = pt.isec.pd.cotravel.entities.MemberStatus.ACTIVE order by m.trip.createdAt desc")
    List<Trip> findActiveTripsOfUser(@Param("userId") String userId);
}
