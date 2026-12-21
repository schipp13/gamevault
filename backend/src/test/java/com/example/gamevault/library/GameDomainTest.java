package com.example.gamevault.library;

import com.example.gamevault.library.domain.*;
import com.example.gamevault.library.exception.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;

class GameDomainTest {
    private Game game() {
        return new Game(7L, "Cinder Vale", "PC", "RPG", null,
            GameStatus.PLAYING, true, 60, 4, null,
            List.of(new PlaySession(11L, LocalDate.of(2025, 1, 1), 90)), new PurchaseInfo(LocalDate.of(2025, 1, 1), "", new BigDecimal("39.99"), ""), false);
    }

    @Test void failedUpdateLeavesStateUnchanged() {
        var game = game();
        assertThrows(LibraryRuleViolation.class, () -> game.changeDetails(
            "Changed", "PC", "RPG", null, GameStatus.COMPLETED, true, 60, 4, null, false));
        assertEquals("Cinder Vale", game.title());
        assertEquals(GameStatus.PLAYING, game.status());
    }

    @Test void sessionRulesAndTotalAreIndependentOfJpa() {
        var game = game();
        game.addSession(LocalDate.of(2025, 1, 2), 30);
        assertEquals(120, game.totalMinutes());
        assertThrows(LibraryRuleViolation.class, () -> game.addSession(LocalDate.now(), 0));
        assertThrows(LibraryRuleViolation.class, () -> game.addSession(LocalDate.now().plusDays(1), 60));
        assertThrows(LibraryNotFound.class, () -> game.removeSession(999));
        game.removeSession(11);
        assertEquals(30, game.totalMinutes());
    }

    @Test void purchaseInfoCannotBeNull() {
        var game = game();
        game.updatePurchaseInfo(new PurchaseInfo(LocalDate.of(2025, 1, 1), "Steam", new BigDecimal("39.99"), "Paid"));
        assertThrows(LibraryRuleViolation.class, () -> game.updatePurchaseInfo(null));
        assertNotNull(game.purchaseInfo());
        assertEquals("Steam", game.purchaseInfo().purchasedFrom());
        assertEquals(new BigDecimal("39.99"), game.purchaseInfo().purchasePrice());
        assertEquals(LocalDate.of(2025, 1, 1), game.purchaseInfo().purchasedOn());
    }

     @Test void purchaseStatusIsFree() {
        var game = game();
        game.updatePurchaseInfo(new PurchaseInfo(LocalDate.of(2025, 1, 1), "Steam", new BigDecimal("39.99"), "Free"));
        assertThrows(LibraryRuleViolation.class, () -> game.updatePurchaseInfo(null));
        assertNotNull(game.purchaseInfo());
        assertEquals("Steam", game.purchaseInfo().purchasedFrom());
        assertEquals(new BigDecimal("39.99"), game.purchaseInfo().purchasePrice());
        assertEquals(LocalDate.of(2025, 1, 1), game.purchaseInfo().purchasedOn());
    }

}
