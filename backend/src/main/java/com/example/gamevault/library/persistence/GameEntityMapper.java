package com.example.gamevault.library.persistence;

import com.example.gamevault.library.domain.Game;
import com.example.gamevault.library.domain.PlaySession;
import com.example.gamevault.library.domain.PurchaseInfo;

public final class GameEntityMapper {
    private GameEntityMapper() {}

    public static Game toDomain(GameEntity e) {
        var sessions = e.sessions().stream()
            .map(s -> new PlaySession(s.id(), s.playedOn(), s.minutes())).toList();

        return new Game(e.id(), e.title(), e.platform(), e.genre(), e.description(),
            e.status(), e.favorite(), e.progress(), e.rating(), e.review(), sessions, toDomain(e.getPurchaseInfo()), e.archived());
    }

    public static GameEntity newEntity(Game game) {
        if (game.id() != null || !game.sessions().isEmpty()) {
            throw new IllegalArgumentException("New games must not have an ID or sessions.");
        }
        GameEntity entity = new GameEntity();
        copyDetails(game, entity);
        return entity;
    }

    // Copy scalar values only. Never replace the managed collection or ID.
    public static void copyDetails(Game game, GameEntity entity) {
        entity.applyDetails(game.title(), game.platform(), game.genre(), game.description(),
            game.status(), game.favorite(), game.progress(), game.rating(), game.review(), game.archived());

        entity.setPurchaseInfo(toEmbeddable(game.purchaseInfo()));
    }

    public static void appendSession(GameEntity entity, PlaySession session) {
        if (session.id() != null) throw new IllegalArgumentException("Expected a new session.");
        entity.appendSession(new PlaySessionEntity(entity, session.playedOn(), session.minutes()));
    }

    public static void updateSession(GameEntity entity, long sessionId, 
                                     java.time.LocalDate playedOn, int minutes) {
        entity.updateSession(sessionId, playedOn, minutes);
    }

    public static void removeSession(GameEntity entity, long sessionId) {
        entity.removeSession(sessionId);
    }

    private static PurchaseInfo toDomain(PurchaseInfoEmbeddable entity){
        if(entity == null){
            return null;
        }
        return new PurchaseInfo(entity.getPurchasedOn(), entity.getPurchasedFrom(), entity.getPurchasePrice(), entity.getPurchaseStatus());
    }

    private static PurchaseInfoEmbeddable toEmbeddable(PurchaseInfo purchaseInfo) {
        if (purchaseInfo == null) {
            return null;
        }

        return new PurchaseInfoEmbeddable(
            purchaseInfo.purchasedOn(),
            purchaseInfo.purchasedFrom(),
            purchaseInfo.purchasePrice(),
            purchaseInfo.purchaseStatus()
        );
    }
}
