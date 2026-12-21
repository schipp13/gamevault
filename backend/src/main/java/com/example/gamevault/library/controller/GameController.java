package com.example.gamevault.library.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;
import com.example.gamevault.library.dto.*;
import com.example.gamevault.library.service.GameService;


@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService service;
    public GameController(GameService service) { this.service = service; }

    @GetMapping
    public List<GameDetails> list() { return service.list(); }

    @GetMapping("/active")
    public List<GameDetails> getActiveGames() {
        return service.activeGamesList();
    }    

    @GetMapping("/archived")
    public List<GameDetails> getArchivedGames() {
        return service.archivedGamesList();
    }   

    @GetMapping("/{id}")
    public GameDetails get(@PathVariable("id") long id) { return service.get(id); }

    @PostMapping
    public ResponseEntity<GameDetails> create(@Valid @RequestBody GameRequest request) {
        GameDetails result = service.create(request);
        return ResponseEntity.created(URI.create("/api/games/" + result.id())).body(result);
    }

    @PutMapping("/{id}")
    public GameDetails update(@PathVariable("id") long id, @Valid @RequestBody GameRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/sessions")
    public GameDetails addSession(@PathVariable("id") long id,
                               @Valid @RequestBody SessionRequest request) {
        return service.addSession(id, request);
    }

    @PutMapping("/{id}/sessions/{sessionId}")
    public GameDetails updateSession(@PathVariable("id") long id, 
                                     @PathVariable("sessionId") long sessionId,
                                     @Valid @RequestBody SessionRequest request) {
        return service.updateSession(id, sessionId, request);
    }


    @DeleteMapping("/{id}/sessions/{sessionId}")
    public GameDetails deleteSession(@PathVariable("id") long id,
                                  @PathVariable("sessionId") long sessionId) {
        return service.deleteSession(id, sessionId);
    }
}
