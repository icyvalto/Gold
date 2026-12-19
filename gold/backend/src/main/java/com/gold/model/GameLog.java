package com.gold.model;

import jakarta.persistence.*;

import java.time.Instant;

/** History of every play: shows on the player's home page. */
@Entity
@Table(name = "game_logs")
public class GameLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private GameType game;

    /** Null for dice (dice has no rarity). */
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Rarity rarity;

    @Column(nullable = false)
    private long pointsWon;

    private String detail;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected GameLog() { }

    public GameLog(User user, GameType game, Rarity rarity, long pointsWon, String detail) {
        this.user = user;
        this.game = game;
        this.rarity = rarity;
        this.pointsWon = pointsWon;
        this.detail = detail;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public GameType getGame() { return game; }
    public Rarity getRarity() { return rarity; }
    public long getPointsWon() { return pointsWon; }
    public String getDetail() { return detail; }
    public Instant getCreatedAt() { return createdAt; }
}
