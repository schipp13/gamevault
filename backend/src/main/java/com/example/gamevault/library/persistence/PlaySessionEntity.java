package com.example.gamevault.library.persistence;

import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "play_sessions")
public class PlaySessionEntity {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many-to-one relationship with GameEntity, with lazy loading and non-nullable foreign key.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private GameEntity game;

    @Column(nullable = false) 
    private LocalDate playedOn;

    @Column(nullable = false) 
    private int minutes;

    protected PlaySessionEntity() {}

    // Constructor for creating a new PlaySessionEntity with the associated GameEntity, played date, and duration in minutes.
    PlaySessionEntity(GameEntity game, LocalDate playedOn, int minutes) {
        this.game = game;
        this.playedOn = playedOn;
        this.minutes = minutes;
    }

    // Update the played date and duration in minutes for this PlaySessionEntity.
    void update(LocalDate playedOn, int minutes) {
        this.playedOn = playedOn;
        this.minutes = minutes;
    }

    // Only called when removing an owned child that will be deleted.
    void detachFromGame() { this.game = null; }

    // Getters for the entity fields, providing access to the id, playedOn date, and minutes played.
    public Long id() { return id; }
    public LocalDate playedOn() { return playedOn; }
    public int minutes() { return minutes; }
    
}
