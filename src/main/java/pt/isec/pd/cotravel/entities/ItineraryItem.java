package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * Atividade do itinerário, criada ao consolidar uma ronda com vencedora.
 * title, description, estimatedCostPerPerson e roundNumber do contrato vêm da proposta
 * (proposal.getTitle(), proposal.getRound().getRoundNumber(), ...), para não duplicar dados.
 * Tem optimistic locking (@Version → 409 se desatualizado).
 */
@Entity
@Table(name = "itinerary_items")
public class ItineraryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    /** Guardado para listar o itinerário e apagar em cascata com a viagem. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    /** A proposta vencedora (uma proposta dá no máximo uma atividade). */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proposal_id", nullable = false, unique = true)
    private Proposal proposal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ItineraryStatus status = ItineraryStatus.PENDING;

    @Column(name = "approved_at", nullable = false, updatable = false)
    private Instant approvedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Version
    private long version;

    protected ItineraryItem() {
    }

    public ItineraryItem(Trip trip, Proposal proposal) {
        this.trip = trip;
        this.proposal = proposal;
    }

    @PrePersist
    void onCreate() {
        approvedAt = Instant.now();
    }

    /** Muda o estado e mantém completedAt coerente. */
    public void changeStatus(ItineraryStatus newStatus) {
        this.status = newStatus;
        this.completedAt = newStatus == ItineraryStatus.COMPLETED ? Instant.now() : null;
    }

    public String getId() { return id; }
    public Trip getTrip() { return trip; }
    public Proposal getProposal() { return proposal; }
    public ItineraryStatus getStatus() { return status; }
    public Instant getApprovedAt() { return approvedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public long getVersion() { return version; }
}
