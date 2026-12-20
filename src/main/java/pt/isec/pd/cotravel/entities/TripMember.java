package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Participação de um utilizador numa viagem (liga User a Trip).
 * Quem sai ou é removido não é apagado: muda o status para LEFT/REMOVED.
 * username e displayName do MemberResponse vêm de user.
 */
@Entity
@Table(name = "trip_members",
        uniqueConstraints = @UniqueConstraint(name = "uk_member_trip_user", columnNames = {"trip_id", "user_id"}))
public class TripMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TripRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MemberStatus status = MemberStatus.ACTIVE;

    /** Restrições confidenciais só desta viagem (nunca expostas aos outros membros). */
    @Column(name = "trip_restrictions", length = 2000)
    private String tripRestrictions;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    protected TripMember() {
    }

    public TripMember(Trip trip, User user, TripRole role) {
        this.trip = trip;
        this.user = user;
        this.role = role;
    }

    @PrePersist
    void onCreate() {
        joinedAt = Instant.now();
    }

    public boolean isActive() { return status == MemberStatus.ACTIVE; }
    public boolean isHost() { return role == TripRole.HOST; }

    public String getId() { return id; }
    public Trip getTrip() { return trip; }
    public User getUser() { return user; }
    public TripRole getRole() { return role; }
    public void setRole(TripRole role) { this.role = role; }
    public MemberStatus getStatus() { return status; }
    public void setStatus(MemberStatus status) { this.status = status; }
    public String getTripRestrictions() { return tripRestrictions; }
    public void setTripRestrictions(String tripRestrictions) { this.tripRestrictions = tripRestrictions; }
    public Instant getJoinedAt() { return joinedAt; }
    /** Usado ao reentrar numa viagem que tinha deixado. */
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }
}
