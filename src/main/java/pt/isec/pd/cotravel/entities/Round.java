package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Ronda de decisão de uma viagem. Tem optimistic locking (@Version → 409 se desatualizado).
 * Não ficam guardados (calculam-se no serviço):
 *  - memberCount, notesSubmittedCount, readyCount (contagens);
 *  - winnerProposalId (é a proposta da ronda com status APPROVED);
 *  - leva atual (o maior batchNumber das propostas da ronda).
 */
@Entity
@Table(name = "rounds",
        uniqueConstraints = @UniqueConstraint(name = "uk_round_trip_number", columnNames = {"trip_id", "round_number"}))
public class Round {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(name = "round_number", nullable = false)
    private int roundNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoundStatus status = RoundStatus.COLLECTING_NOTES;

    @Enumerated(EnumType.STRING)
    @Column(name = "starting_location_type", nullable = false, length = 15)
    private StartingLocationType startingLocationType;

    @Column(name = "starting_location_value", length = 200)
    private String startingLocationValue;

    @Column(name = "deadlock_diagnosis", length = 2000)
    private String deadlockDiagnosis;

    @Version
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "round", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RoundNote> notes = new ArrayList<>();

    // Boletins antes das propostas, para os votos serem apagados antes das propostas que referem
    @OneToMany(mappedBy = "round", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ballot> ballots = new ArrayList<>();

    @OneToMany(mappedBy = "round", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("batchNumber ASC")
    private List<Proposal> proposals = new ArrayList<>();

    protected Round() {
    }

    public Round(Trip trip, int roundNumber, StartingLocationType startingLocationType, String startingLocationValue) {
        this.trip = trip;
        this.roundNumber = roundNumber;
        this.startingLocationType = startingLocationType;
        this.startingLocationValue = startingLocationValue;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public boolean isActive() {
        return status == RoundStatus.COLLECTING_NOTES || status == RoundStatus.OPEN_VOTING;
    }

    public String getId() { return id; }
    public Trip getTrip() { return trip; }
    public int getRoundNumber() { return roundNumber; }
    public RoundStatus getStatus() { return status; }
    public void setStatus(RoundStatus status) { this.status = status; }
    public StartingLocationType getStartingLocationType() { return startingLocationType; }
    public String getStartingLocationValue() { return startingLocationValue; }
    public String getDeadlockDiagnosis() { return deadlockDiagnosis; }
    public void setDeadlockDiagnosis(String deadlockDiagnosis) { this.deadlockDiagnosis = deadlockDiagnosis; }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public List<RoundNote> getNotes() { return notes; }
    public List<Ballot> getBallots() { return ballots; }
    public List<Proposal> getProposals() { return proposals; }
}
