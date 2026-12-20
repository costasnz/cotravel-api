package pt.isec.pd.cotravel.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.isec.pd.cotravel.entities.Invitation;
import pt.isec.pd.cotravel.entities.InvitationStatus;

import java.util.List;

public interface InvitationRepository extends JpaRepository<Invitation, String> {
    List<Invitation> findByInviteeIdAndStatusOrderByCreatedAtDesc(String inviteeId, InvitationStatus status);
    boolean existsByTripIdAndInviteeIdAndStatus(String tripId, String inviteeId, InvitationStatus status);
}
