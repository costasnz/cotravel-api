package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Boletim de voto de um membro numa leva de uma ronda. Com ready=true fica bloqueado. */
@Entity
@Table(name = "ballots",
        uniqueConstraints = @UniqueConstraint(name = "uk_ballot_round_member_batch",
                columnNames = {"round_id", "member_id", "batch_number"}))
public class Ballot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "round_id", nullable = false)
    private Round round;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private TripMember member;

    @Column(name = "batch_number", nullable = false)
    private int batchNumber;

    @Column(nullable = false)
    private boolean ready = false;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "ballot", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Vote> votes = new ArrayList<>();

    protected Ballot() {
    }

    public Ballot(Round round, TripMember member, int batchNumber) {
        this.round = round;
        this.member = member;
        this.batchNumber = batchNumber;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }

    /** Substitui os votos do boletim (o PUT envia sempre a lista completa). */
    public void replaceVote(Proposal proposal, VoteValue value) {
        for (Vote v : votes) {
            if (v.getProposal().getId().equals(proposal.getId())) {
                v.setValue(value);
                return;
            }
        }
        votes.add(new Vote(this, proposal, value));
    }

    public String getId() { return id; }
    public Round getRound() { return round; }
    public TripMember getMember() { return member; }
    public int getBatchNumber() { return batchNumber; }
    public boolean isReady() { return ready; }
    public void setReady(boolean ready) { this.ready = ready; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<Vote> getVotes() { return votes; }
}
