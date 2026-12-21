package com.example.gamevault.library.service;

import com.example.gamevault.library.LibrarySummaryReader;
import com.example.gamevault.library.domain.Game;
import com.example.gamevault.library.domain.GameStatus;
import com.example.gamevault.library.dto.*;
import com.example.gamevault.library.exception.LibraryNotFound;
import com.example.gamevault.library.exception.LibraryRuleViolation;
import com.example.gamevault.library.mapper.GameMapper;
import com.example.gamevault.library.persistence.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class GameService implements LibrarySummaryReader {
    private final GameRepository repository;

    public GameService(GameRepository repository) { this.repository = repository; }

    public List<GameDetails> list() {
        return repository.findAllByOrderByTitleAscIdAsc().stream()
            .map(GameService::details).toList();
    }

    public GameDetails get(long id) { return details(requireEntity(id)); }

    public List<GameDetails> archivedGamesList() {
        return repository.findAllByArchivedTrueOrderByTitleAscIdAsc().stream()
        .map(GameService::details).toList();
    }

    public List<GameDetails> activeGamesList() {
        return  repository.findAllByArchivedFalseOrderByTitleAscIdAsc().stream().map(GameService::details).toList();
    }

    @Transactional
    public GameDetails create(GameRequest request) {
        Game game = GameMapper.fromRequest(request);
        GameEntity entity = GameEntityMapper.newEntity(game);
        return details(repository.saveAndFlush(entity));
    }

    @Transactional
    public GameDetails update(long id, GameRequest request) {
        GameEntity entity = requireEntity(id);
        Game game = GameEntityMapper.toDomain(entity);
        GameMapper.applyRequest(request, game);
        GameEntityMapper.copyDetails(game, entity);
        return GameMapper.toDetails(game);
    }

    @Transactional
    public void delete(long id) { repository.delete(requireEntity(id)); }

    @Transactional
    public GameDetails addSession(long id, SessionRequest request) {
        if (request.minutes() == null) throw new LibraryRuleViolation("Minutes are required.");
        GameEntity entity = requireEntity(id);
        Game game = GameEntityMapper.toDomain(entity);
        var session = game.addSession(request.playedOn(), request.minutes());
        GameEntityMapper.appendSession(entity, session);
        repository.flush(); // Obtain the generated child ID before mapping the response.
        return details(entity);
    }

    @Transactional
    public GameDetails updateSession(long id, long sessionId, SessionRequest request) {
        if (request.minutes() == null) throw new LibraryRuleViolation("Minutes are required.");
        GameEntity entity = requireEntity(id);
        Game game = GameEntityMapper.toDomain(entity);
        game.updateSession(sessionId, request.playedOn(), request.minutes());
        GameEntityMapper.updateSession(entity, sessionId, request.playedOn(), request.minutes());
        return details(entity);
    }

    @Transactional
    public GameDetails deleteSession(long id, long sessionId) {
        GameEntity entity = requireEntity(id);
        Game game = GameEntityMapper.toDomain(entity);
        game.removeSession(sessionId);
        GameEntityMapper.removeSession(entity, sessionId);
        return GameMapper.toDetails(game);
    }

    @Override
    public Summary summary() {
        var games = repository.findAllByOrderByTitleAscIdAsc().stream()
            .map(GameEntityMapper::toDomain).toList();
        return new Summary(games.size(),
            games.stream().mapToLong(Game::totalMinutes).sum(),
            games.stream().filter(Game::favorite).count(),
            games.stream().filter(g -> g.status() == GameStatus.PLAYING).count(),
            games.stream().filter(g -> g.status() == GameStatus.COMPLETED).count(),
            games.stream().filter(g -> g.status() == GameStatus.BACKLOG).count());
    }

    private GameEntity requireEntity(long id) {
        return repository.findById(id)
            .orElseThrow(() -> new LibraryNotFound("Game not found: " + id));
    }

    private static GameDetails details(GameEntity entity) {
        return GameMapper.toDetails(GameEntityMapper.toDomain(entity));
    }
}
