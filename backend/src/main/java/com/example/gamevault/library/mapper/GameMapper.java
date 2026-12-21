package com.example.gamevault.library.mapper;

import com.example.gamevault.library.domain.Game;
import com.example.gamevault.library.dto.*;
import com.example.gamevault.library.exception.LibraryRuleViolation;
import java.util.List;

public final class GameMapper {
    private GameMapper() {}
    
    public static Game fromRequest(GameRequest r) {
        requireFields(r);

        return new Game(null, r.title(), r.platform(), r.genre(), r.description(),
            r.status(), r.favorite(), r.progress(), r.rating(), r.review(), List.of(), r.purchaseInfo(), r.archived());    
    }

    public static void applyRequest(GameRequest r, Game g) {
        requireFields(r);
        g.changeDetails(r.title(), r.platform(), r.genre(), r.description(),
            r.status(), r.favorite(), r.progress(), r.rating(), r.review(), r.archived());

        if(r.purchaseInfo() != null) {
            g.updatePurchaseInfo(r.purchaseInfo());
        }      
    }

    public static GameDetails toDetails(Game g) {
        var sessions = g.sessions().stream()
            .map(s -> new SessionDetails(s.id(), s.playedOn(), s.minutes())).toList();
            
        return new GameDetails(g.id(), g.title(), g.platform(), g.genre(), g.description(),
            g.status(), g.favorite(), g.progress(), g.rating(), g.review(),
            g.totalMinutes(), sessions, g.purchaseInfo(), g.archived());
    }

    private static void requireFields(GameRequest r) {
        if (r.favorite() == null || r.progress() == null) {
            throw new LibraryRuleViolation("Favorite and progress are required.");
        }
    }
}
