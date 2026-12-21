package com.example.gamevault.library.dto;

import com.example.gamevault.library.domain.GameStatus;
import com.example.gamevault.library.domain.PurchaseInfo;
import java.util.List;

public record GameDetails(
    Long id, String title, String platform, String genre,
    String description, GameStatus status, boolean favorite,
    int progress, Integer rating, String review,
    long totalMinutes, List<SessionDetails> sessions, PurchaseInfo purchaseInfo, boolean archived
) {
    public GameDetails {
        sessions = List.copyOf(sessions);
    }
}
