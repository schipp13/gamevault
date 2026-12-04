package com.example.gamevault.library.domain;

import com.example.gamevault.library.exception.LibraryRuleViolation;
import java.time.LocalDate;

public record PlaySession(Long id, LocalDate playedOn, int minutes) {
    public PlaySession {
        if (playedOn == null) throw new LibraryRuleViolation("Play date is required.");
        if (minutes < 1 || minutes > 1440) {
            throw new LibraryRuleViolation("Session must be between 1 and 1440 minutes.");
        }
    }

    public PlaySession update(LocalDate playedOn, int minutes) {
        return new PlaySession(id, playedOn, minutes);
    }
}
