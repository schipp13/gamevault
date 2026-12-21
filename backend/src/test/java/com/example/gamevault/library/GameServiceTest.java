package com.example.gamevault.library;

import com.example.gamevault.library.domain.*;
import com.example.gamevault.library.dto.*;
import com.example.gamevault.library.exception.*;
import com.example.gamevault.library.mapper.GameMapper;
import com.example.gamevault.library.persistence.*;
import com.example.gamevault.library.service.GameService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;

class GameServiceTest {
    private final GameRepository repository = mock(GameRepository.class);
    private final GameService service = new GameService(repository);

    private GameRequest request(GameStatus status, int progress) {
      return new GameRequest("Test Game", "PC", "RPG", "A test game",
            status, false, progress, 5, "Great game!",
            new PurchaseInfo(LocalDate.of(2024, 1, 1), "Steam", BigDecimal.valueOf(59.99), ""), false);
    }

    private GameEntity existingEntity() {
        var entity = GameEntityMapper.newEntity(GameMapper.fromRequest(request(GameStatus.PLAYING, 60)));
        ReflectionTestUtils.setField(entity, "id", 7L); // Simulate SQL identity, test only.
        GameEntityMapper.appendSession(entity, new PlaySession(null, LocalDate.of(2025, 1, 1), 90));
        ReflectionTestUtils.setField(entity.sessions().get(0), "id", 11L);
        return entity;
    }

    @Test void rejectsIncompleteCompletedGame() {
        assertThrows(LibraryRuleViolation.class,
            () -> service.create(request(GameStatus.COMPLETED, 60)));
        verifyNoInteractions(repository);
    }

    @Test void missingGameThrowsUsefulException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(LibraryNotFound.class, () -> service.get(999));
    }

    @Test void summaryCountsSessionsAndFavorites() {
        when(repository.findAllByOrderByTitleAscIdAsc()).thenReturn(List.of(existingEntity()));
        var summary = service.summary();
        assertEquals(1, summary.totalGames());
        assertEquals(90, summary.totalMinutes());
        assertEquals(1, summary.favorites());
    }

    @Test void updateUsesExistingEntityAndPreservesSessions() {
        var entity = existingEntity();
        var originalSession = entity.sessions().get(0);
        when(repository.findById(7L)).thenReturn(Optional.of(entity));
        var result = service.update(7, request(GameStatus.COMPLETED, 100));
        assertEquals(GameStatus.COMPLETED, result.status());
        assertEquals(GameStatus.COMPLETED, entity.status());
        assertEquals(90, result.totalMinutes());
        assertEquals(7L, result.id());
        assertEquals(11L, result.sessions().get(0).id());
        assertSame(originalSession, entity.sessions().get(0));
        verify(repository, never()).save(any());
    }

    @Test void createMapsSavedIdentityIntoResponse() {
        when(repository.saveAndFlush(any(GameEntity.class))).thenAnswer(invocation -> {
            GameEntity entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 21L);
            return entity;
        });
        var result = service.create(request(GameStatus.BACKLOG, 0));
        assertEquals(21L, result.id());
        assertEquals(0, result.totalMinutes());
        verify(repository).saveAndFlush(any(GameEntity.class));
    }

    @Test void removingSessionFromWrongGameDoesNotModifyEntity() {
        var entity = existingEntity();
        when(repository.findById(7L)).thenReturn(Optional.of(entity));
        assertThrows(LibraryNotFound.class, () -> service.deleteSession(7, 99));
        assertEquals(1, entity.sessions().size());
    }
    
    @Test void addingSessionReturnsGeneratedIdentity() {
        var entity = existingEntity();
        when(repository.findById(7L)).thenReturn(Optional.of(entity));
        doAnswer(invocation -> {
            ReflectionTestUtils.setField(entity.sessions().get(1), "id", 12L);
            return null;
        }).when(repository).flush();
        var result = service.addSession(7L,
            new SessionRequest(LocalDate.of(2025, 1, 2), 30));
        assertEquals(120, result.totalMinutes());
        assertEquals(12L, result.sessions().get(0).id());
        assertEquals(2, entity.sessions().size());
        verify(repository).flush();
    }

    @Test void removingOwnedSessionUpdatesEntityAndResponse() {
        var entity = existingEntity();
        when(repository.findById(7L)).thenReturn(Optional.of(entity));
        var result = service.deleteSession(7L, 11L);
        assertEquals(0, result.totalMinutes());
        assertTrue(result.sessions().isEmpty());
        assertTrue(entity.sessions().isEmpty());
    }
}
