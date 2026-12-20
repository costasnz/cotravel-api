package pt.isec.pd.cotravel.entities;

import jakarta.persistence.*;

import java.time.Instant;

/** Utilizador registado. A password guarda-se só como hash BCrypt. */
@Entity
@Table(name = "users") // "user" é palavra reservada em SQL
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "general_restrictions", length = 2000)
    private String generalRestrictions;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected User() {
    }

    public User(String username, String email, String displayName, String passwordHash, String generalRestrictions) {
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.generalRestrictions = generalRestrictions;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getGeneralRestrictions() { return generalRestrictions; }
    public void setGeneralRestrictions(String generalRestrictions) { this.generalRestrictions = generalRestrictions; }
    public Instant getCreatedAt() { return createdAt; }
}
