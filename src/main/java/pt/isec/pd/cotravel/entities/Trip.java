package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Viagem de grupo. O HOST não fica guardado aqui: é o TripMember com role HOST.
 * myRole e memberCount do TripResponse calculam-se no serviço.
 * Apagar a viagem apaga em cascata membros, convites, rondas e itinerário.
 */
@Entity
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(name = "reference_location", nullable = false, length = 200)
    private String referenceLocation;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "invite_code", nullable = false, unique = true, length = 20)
    private String inviteCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TripMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Invitation> invitations = new ArrayList<>();

    // O itinerário vem antes das rondas para ser apagado primeiro (refere propostas das rondas)
    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItineraryItem> itineraryItems = new ArrayList<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("roundNumber ASC")
    private List<Round> rounds = new ArrayList<>();

    protected Trip() {
    }

    public Trip(String title, String description, String referenceLocation,
                LocalDate startDate, LocalDate endDate, String inviteCode) {
        this.title = title;
        this.description = description;
        this.referenceLocation = referenceLocation;
        this.startDate = startDate;
        this.endDate = endDate;
        this.inviteCode = inviteCode;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    /** Mantém os dois lados da relação coerentes. */
    public TripMember addMember(User user, TripRole role) {
        TripMember m = new TripMember(this, user, role);
        members.add(m);
        return m;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReferenceLocation() { return referenceLocation; }
    public void setReferenceLocation(String referenceLocation) { this.referenceLocation = referenceLocation; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }
    public Instant getCreatedAt() { return createdAt; }
    public List<TripMember> getMembers() { return members; }
    public List<Invitation> getInvitations() { return invitations; }
    public List<ItineraryItem> getItineraryItems() { return itineraryItems; }
    public List<Round> getRounds() { return rounds; }
}
