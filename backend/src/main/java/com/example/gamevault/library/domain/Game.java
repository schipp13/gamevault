package com.example.gamevault.library.domain;

import com.example.gamevault.library.exception.LibraryNotFound;
import com.example.gamevault.library.exception.LibraryRuleViolation;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class Game {
    private final Long id;
    private String title;
    private String platform;
    private String genre;
    private String description;
    private GameStatus status;
    private boolean favorite;
    private int progress;
    private Integer rating;
    private String review;
    private final List<PlaySession> sessions;
    private PurchaseInfo purchaseInfo;
    private boolean archived;

    // A null ID means a new game. Existing IDs and sessions come from persistence.
    public Game(Long id, String title, String platform, String genre,
                String description, GameStatus status, boolean favorite,
                int progress, Integer rating, String review,
                List<PlaySession> sessions, PurchaseInfo purchaseInfo, boolean archived) {
                    
        this.id = id;
        this.sessions = new ArrayList<>(sessions);
        changeDetails(title, platform, genre, description, status, favorite,
            progress, rating, review, archived);

        this.purchaseInfo = purchaseInfo;
    }

    public void changeDetails(String title, String platform, String genre,
                              String description, GameStatus status, boolean favorite,
                              int progress, Integer rating, String review, boolean archived) {

        // Validate everything before mutating anything.
        String cleanTitle = required(title, 120, "Title");
        String cleanPlatform = required(platform, 60, "Platform");
        String cleanGenre = required(genre, 60, "Genre");
        checkLength(description, 1500, "Description");
        checkLength(review, 2000, "Review");

        if (status == null) throw new LibraryRuleViolation("Status is required.");
        if (progress < 0 || progress > 100) {
            throw new LibraryRuleViolation("Progress must be between 0 and 100.");
        }
        if (status == GameStatus.COMPLETED && progress != 100) {
            throw new LibraryRuleViolation("Completed games must have 100% progress.");
        }
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new LibraryRuleViolation("Rating must be between 1 and 5.");
        }

        this.title = cleanTitle;
        this.platform = cleanPlatform;
        this.genre = cleanGenre;
        this.description = description;
        this.status = status;
        this.favorite = favorite;
        this.progress = progress;
        this.rating = rating;
        this.review = review;   
        
        this.archived = archived;     
    }

    public void updatePurchaseInfo(PurchaseInfo purchaseInfo) {
        if (purchaseInfo == null) {
            throw new LibraryRuleViolation(
                "Purchase information cannot be null."
            );
        }   

        this.purchaseInfo = purchaseInfo;
    }

    public PlaySession addSession(LocalDate playedOn, int minutes) {
        if (playedOn == null || playedOn.isAfter(LocalDate.now())) {
            throw new LibraryRuleViolation("Play date must be today or earlier.");
        }
        PlaySession session = new PlaySession(null, playedOn, minutes);
        sessions.add(session);
        return session;
    }

    public void updateSession(long sessionId, LocalDate playedOn, int minutes) {
        PlaySession session = sessions.stream()
            .filter(s -> Objects.equals(s.id(), sessionId))
            .findFirst()
            .orElseThrow(() -> new LibraryNotFound("Session not found: " + sessionId));
        session.update(playedOn, minutes);
    }

    public void removeSession(long sessionId) {
        if (!sessions.removeIf(s -> Objects.equals(s.id(), sessionId))) {
            throw new LibraryNotFound("Session not found: " + sessionId);
        }
    }

    public long totalMinutes() {
        return sessions.stream().mapToLong(PlaySession::minutes).sum();
    }

    private static String required(String value, int max, String field) {
        if (value == null || value.isBlank()) {
            throw new LibraryRuleViolation(field + " is required.");
        }
        checkLength(value, max, field);
        return value.strip();
    }

    private static void checkLength(String value, int max, String field) {
        if (value != null && value.length() > max) {
            throw new LibraryRuleViolation(field + " is too long.");
        }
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
    public List<PlaySession> sessions() {
        return sessions.stream().sorted(
            Comparator.comparing(PlaySession::playedOn).reversed()
                .thenComparing(PlaySession::id,
                    Comparator.nullsLast(Comparator.reverseOrder()))
        ).toList();
    }
    public PurchaseInfo purchaseInfo(){ return purchaseInfo;}    
    public boolean archived() {return archived; }

}
