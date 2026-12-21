package com.example.gamevault.library.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<GameEntity, Long> {
    @EntityGraph(attributePaths = "sessions")
    List<GameEntity> findAllByOrderByTitleAscIdAsc();

    @EntityGraph(attributePaths = "sessions")
    List<GameEntity> findAllByArchivedFalseOrderByTitleAscIdAsc();

    @Override
    @EntityGraph(attributePaths = "sessions")
    Optional<GameEntity> findById(Long id);

    @EntityGraph(attributePaths = "sessions")
    List<GameEntity> findAllByArchivedTrueOrderByTitleAscIdAsc();
}
