package com.example.gamevault.library.persistence;

import com.example.gamevault.library.domain.GameStatus;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "games")
public class GameEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120) 
    private String title;

    @Column(nullable = false, length = 60) 
    private String platform;

    @Column(nullable = false, length = 60)
     private String genre;

    @Column(length = 1500) 
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20) 
    private GameStatus status;

    @Column(nullable = false)
     private boolean favorite;

    @Column(nullable = false)
     private int progress;

    private Integer rating;

    @Column(length = 2000) 
    private String review;

    @Column(nullable = false)
    private boolean archived;

    // One-to-many relationship with PlaySessionEntity, with cascade operations and orphan removal.
    @OneToMany(mappedBy = "game", 
    cascade = CascadeType.ALL, 
    orphanRemoval = true)
    
    // Order sessions by playedOn descending, then by id descending to ensure consistent ordering.
    @OrderBy("playedOn DESC, id DESC")
    private List<PlaySessionEntity> sessions = new ArrayList<>();

    @Embedded
    private PurchaseInfoEmbeddable purchaseInfo;

    protected GameEntity() {} // JPA constructor; mapper is in this package.

    void applyDetails(String title, String platform, String genre,
                      String description, GameStatus status, boolean favorite,
                      int progress, Integer rating, String review, boolean archived) {

        this.title = title;
        this.platform = platform;
        this.genre = genre;
        this.description = description;
        this.status = status;
        this.favorite = favorite;
        this.progress = progress;
        this.rating = rating;
        this.review = review;
        this.archived = archived;
    }

    void appendSession(PlaySessionEntity session) { 
        sessions.add(session); 
    }

    void updateSession(long sessionId, java.time.LocalDate playedOn, int minutes) {
        for (PlaySessionEntity session : sessions) {
            if (Objects.equals(session.id(), sessionId)) {
                session.update(playedOn, minutes);
                return;
            }
        }
        throw new IllegalStateException("Mapped session not found: " + sessionId);
    }

    void removeSession(long sessionId) {
        var iterator = sessions.iterator();
        while (iterator.hasNext()) {
            PlaySessionEntity session = iterator.next();
            if (Objects.equals(session.id(), sessionId)) {
                iterator.remove();
                session.detachFromGame();
                return;
            }
        }
        throw new IllegalStateException("Mapped session not found: " + sessionId);
    }

    void setPurchaseInfo(PurchaseInfoEmbeddable purchaseInfo) {
        this.purchaseInfo = purchaseInfo;
    }

    PurchaseInfoEmbeddable getPurchaseInfo() {
        return purchaseInfo;
    }

    public Long id() { return id; }
    public String title() { return title; }
    public String platform() { return platform; }
    public String genre() { return genre; }
    public String description() { return description; }
    public GameStatus status() { return status; }
    public boolean favorite() { return favorite; }
    public int progress() { return progress; }
    public Integer rating() { return rating; }
    public String review() { return review; }
    public boolean archived() { return archived;}
    public List<PlaySessionEntity> sessions() { return List.copyOf(sessions); }
}