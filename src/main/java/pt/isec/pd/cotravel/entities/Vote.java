package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

/** Voto de um boletim numa proposta (um por proposta em cada boletim). */
@Entity
@Table(name = "votes",
        uniqueConstraints = @UniqueConstraint(name = "uk_vote_ballot_proposal", columnNames = {"ballot_id", "proposal_id"}))
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ballot_id", nullable = false)
    private Ballot ballot;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proposal_id", nullable = false)
    private Proposal proposal;

    @Enumerated(EnumType.STRING)
    @Column(name = "vote", nullable = false, length = 10)
    private VoteValue value;

    protected Vote() {
    }

    public Vote(Ballot ballot, Proposal proposal, VoteValue value) {
        this.ballot = ballot;
        this.proposal = proposal;
        this.value = value;
    }

    public String getId() { return id; }
    public Ballot getBallot() { return ballot; }
    public Proposal getProposal() { return proposal; }
    public VoteValue getValue() { return value; }
    public void setValue(VoteValue value) { this.value = value; }
}
