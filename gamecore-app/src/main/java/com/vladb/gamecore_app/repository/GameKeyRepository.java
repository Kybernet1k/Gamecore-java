package com.vladb.gamecore_app.repository;

import com.vladb.gamecore_app.entity.GameKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameKeyRepository extends JpaRepository<GameKey, Integer> {
    List<GameKey> findByGame_GameNameContainingIgnoreCase(String gameName);
    List<GameKey> findByGame_GameIdAndIsUsedFalse(Integer gameId);

    List<GameKey> findByIsUsedTrue();
    void deleteByIsUsedTrue();
}
