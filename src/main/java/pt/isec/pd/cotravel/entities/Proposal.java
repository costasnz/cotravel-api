package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * Proposta submetida pelo HOST numa leva (batch) de uma ronda.
 * O resultado (approve/reject/abstain) não fica guardado: conta-se a partir dos votos
 * e só se mostra depois de consolidar (status diferente de OPEN).
 */
@Entity
@Table(name = "proposals")
public class Proposal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "round_id", nullable = false)
    private Round round;

    @Column(name = "batch_number", nullable = false)
    private int batchNumber;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "estimated_cost_per_person", precision = 10, scale = 2)
    private BigDecimal estimatedCostPerPerson;

    @Column(name = "travel_time_minutes")
    private Integer travelTimeMinutes;

    @Column(name = "transport_mode", length = 100)
    private String transportMode;

    @Column(length = 2000)
    private String justification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ProposalStatus status = ProposalStatus.OPEN;

    protected Proposal() {
    }

    public Proposal(Round round, int batchNumber, String title, String description,
                    BigDecimal estimatedCostPerPerson, Integer travelTimeMinutes,
                    String transportMode, String justification) {
        this.round = round;
        this.batchNumber = batchNumber;
        this.title = title;
        this.description = description;
        this.estimatedCostPerPerson = estimatedCostPerPerson;
        this.travelTimeMinutes = travelTimeMinutes;
        this.transportMode = transportMode;
        this.justification = justification;
    }

    public String getId() { return id; }
    public Round getRound() { return round; }
    public int getBatchNumber() { return batchNumber; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public BigDecimal getEstimatedCostPerPerson() { return estimatedCostPerPerson; }
    public Integer getTravelTimeMinutes() { return travelTimeMinutes; }
    public String getTransportMode() { return transportMode; }
    public String getJustification() { return justification; }
    public ProposalStatus getStatus() { return status; }
    public void setStatus(ProposalStatus status) { this.status = status; }
}
