package com.vladb.gamecore_app.service;

import com.vladb.gamecore_app.entity.GameKey;
import com.vladb.gamecore_app.repository.GameKeyRepository;
import com.vladb.gamecore_app.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameKeyService {
    private final GameKeyRepository gameKeyRepository;
    private final GameRepository gameRepository;

    @Transactional
    public List<GameKey> getAll(String searchGame) {
        log.info("Getting all game keys, searchGame={}", searchGame);
        List<GameKey> keys;
        if (searchGame != null && !searchGame.isBlank()) {
            keys = gameKeyRepository.findByGame_GameNameContainingIgnoreCase(searchGame);
        } else {
            keys = gameKeyRepository.findAll();
        }
        log.info("Found {} game keys", keys.size());
        return keys;
    }

    public GameKey getById(Integer id) {
        log.info("Getting game key by id: {}", id);
        return gameKeyRepository.findById(id).orElseThrow(() -> {
            log.error("Game key not found with id: {}", id);
            return new RuntimeException("Game Key not found");
        });
    }

    public GameKey create(GameKey gameKey) {
        log.info("Creating game key for game id: {}", gameKey.getGame().getGameId());
        gameRepository.findById(gameKey.getGame().getGameId()).orElseThrow(() -> {
            log.error("Game not found with id: {}", gameKey.getGame().getGameId());
            return new RuntimeException("Game not found");
        });
        gameKey.setIsUsed(false);
        GameKey saved = gameKeyRepository.save(gameKey);
        log.info("Game key created with id: {}", saved.getId());
        return saved;
    }

    public void delete(Integer id) {
        log.info("Deleting game key with id: {}", id);
        gameKeyRepository.findById(id).orElseThrow(() -> {
            log.error("Game key not found with id: {}", id);
            return new RuntimeException("Game Key not found");
        });
        gameKeyRepository.deleteById(id);
        log.info("Game key deleted with id: {}", id);
    }
}