package com.example.gamevault.library;

import com.example.gamevault.library.domain.GameStatus;
import com.example.gamevault.library.dto.GameRequest;
import com.example.gamevault.library.dto.SessionRequest;
import com.example.gamevault.library.domain.PurchaseInfo;
import com.example.gamevault.library.exception.LibraryNotFound;
import com.example.gamevault.library.persistence.GameRepository;
import com.example.gamevault.library.service.GameService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_SQL_TESTS", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = "spring.jpa.hibernate.ddl-auto=validate")
@Transactional
class GamePersistenceTest {
    @Autowired GameService service;
    @Autowired GameRepository repository;
    @PersistenceContext EntityManager entityManager;

    @Test
    void persistsUpdatesAndDeletesOwnedSessions() {
        assertEquals("GameVaultDev", entityManager.createNativeQuery("SELECT DB_NAME()").getSingleResult(),
            "Run only against the dedicated local development database");
        String title = "SQL test " + UUID.randomUUID();
        var created = service.create(request(title, 25));
        long id = created.id();
        entityManager.flush();
        entityManager.clear();
        assertEquals(title, service.get(id).title());

        var withSession = service.addSession(id, new SessionRequest(LocalDate.now().minusDays(1), 90));
        long sessionId = withSession.sessions().getFirst().id();
        service.update(id, request(title + " edited", 60));
        entityManager.flush();
        entityManager.clear();
        var updated = service.get(id);
        assertEquals(60, updated.progress());
        assertEquals(90, updated.totalMinutes());
        assertEquals(sessionId, updated.sessions().getFirst().id());

        service.deleteSession(id, sessionId);
        entityManager.flush();
        entityManager.clear();
        assertEquals(0, service.get(id).totalMinutes());
        assertTrue(service.get(id).sessions().isEmpty());
        long lastSessionId = service.addSession(id, new SessionRequest(LocalDate.now().minusDays(1), 30))
            .sessions().getFirst().id();
        service.delete(id);
        entityManager.flush();
        entityManager.clear();
        assertFalse(repository.existsById(id));
        assertNull(entityManager.find(com.example.gamevault.library.persistence.PlaySessionEntity.class, lastSessionId));
        assertThrows(LibraryNotFound.class, () -> service.get(id));
    }

    private GameRequest request(String title, int progress) {
        return new GameRequest(title, "PC", "RPG", null,
            GameStatus.PLAYING, false, progress, null, null, 
            new PurchaseInfo(LocalDate.of(2024, 1, 1), "Steam", BigDecimal.valueOf(59.99), ""), false);
    }
}
