package com.gold.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Google's unique id for this account (the "sub" claim). */
    @Column(nullable = false, unique = true)
    private String googleId;

    private String email;
    private String name;
    private String pictureUrl;

    @Column(nullable = false)
    private long points;

    /**
     * PLAYER or ADMIN. The default in the database is PLAYER, so accounts that existed
     * before roles were added become players automatically.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(10) not null default 'PLAYER'")
    private Role role = Role.PLAYER;

    /** How many dice rolls were used in the current round of 5. */
    @Column(nullable = false)
    private int diceRollsUsed;

    /** When the dice cooldown ends. Null = no cooldown. */
    private Instant diceCooldownUntil;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getGoogleId() { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPictureUrl() { return pictureUrl; }
    public void setPictureUrl(String pictureUrl) { this.pictureUrl = pictureUrl; }
    public long getPoints() { return points; }
    public void setPoints(long points) { this.points = points; }
    public Role getRole() { return role == null ? Role.PLAYER : role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isAdmin() { return getRole() == Role.ADMIN; }
    public int getDiceRollsUsed() { return diceRollsUsed; }
    public void setDiceRollsUsed(int diceRollsUsed) { this.diceRollsUsed = diceRollsUsed; }
    public Instant getDiceCooldownUntil() { return diceCooldownUntil; }
    public void setDiceCooldownUntil(Instant diceCooldownUntil) { this.diceCooldownUntil = diceCooldownUntil; }
    public Instant getCreatedAt() { return createdAt; }
}
