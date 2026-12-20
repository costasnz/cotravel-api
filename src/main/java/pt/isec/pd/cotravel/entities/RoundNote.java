package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.time.Instant;

/** Nota privada de um membro numa ronda (uma por membro por ronda; o PUT substitui). */
@Entity
@Table(name = "round_notes",
        uniqueConstraints = @UniqueConstraint(name = "uk_note_round_member", columnNames = {"round_id", "member_id"}))
public class RoundNote {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "round_id", nullable = false)
    private Round round;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private TripMember member;

    @Column(name = "contextual_notes", length = 2000)
    private String contextualNotes;

    @Column(name = "apply_profile_restrictions", nullable = false)
    private boolean applyProfileRestrictions = true;

    @Column(name = "apply_trip_restrictions", nullable = false)
    private boolean applyTripRestrictions = true;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    protected RoundNote() {
    }

    public RoundNote(Round round, TripMember member) {
        this.round = round;
        this.member = member;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        submittedAt = Instant.now();
    }

    public String getId() { return id; }
    public Round getRound() { return round; }
    public TripMember getMember() { return member; }
    public String getContextualNotes() { return contextualNotes; }
    public void setContextualNotes(String contextualNotes) { this.contextualNotes = contextualNotes; }
    public boolean isApplyProfileRestrictions() { return applyProfileRestrictions; }
    public void setApplyProfileRestrictions(boolean v) { this.applyProfileRestrictions = v; }
    public boolean isApplyTripRestrictions() { return applyTripRestrictions; }
    public void setApplyTripRestrictions(boolean v) { this.applyTripRestrictions = v; }
    public Instant getSubmittedAt() { return submittedAt; }
}
