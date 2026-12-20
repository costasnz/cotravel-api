package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.time.Instant;

/** Convite de um membro para outro utilizador (por username). */
@Entity
@Table(name = "invitations")
public class Invitation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    /** Quem é convidado (o contrato expõe o username). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invitee_id", nullable = false)
    private User invitee;

    /** Quem enviou o convite (o contrato expõe o username em invitedBy). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invited_by_id", nullable = false)
    private User invitedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private InvitationStatus status = InvitationStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Invitation() {
    }

    public Invitation(Trip trip, User invitee, User invitedBy) {
        this.trip = trip;
        this.invitee = invitee;
        this.invitedBy = invitedBy;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public String getId() { return id; }
    public Trip getTrip() { return trip; }
    public User getInvitee() { return invitee; }
    public User getInvitedBy() { return invitedBy; }
    public InvitationStatus getStatus() { return status; }
    public void setStatus(InvitationStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}
