package com.vladb.gamecore_app.service;

import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.repository.GameRepository;
import com.vladb.gamecore_app.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GameService {
    private final GameRepository gameRepository;
    private final GenreRepository genreRepository;

    @Cacheable(value = "games", key = "{#search, #genreId, #minPrice, #maxPrice, #sortOrder}")
    public List<Game> getAllGames(String search, Integer genreId, BigDecimal minPrice, BigDecimal maxPrice, String sortOrder) {
        log.info("Getting all games with filters: search={}, genreId={}, minPrice={}, maxPrice={}, sortOrder={}",
                search, genreId, minPrice, maxPrice, sortOrder);
        List<Game> games = gameRepository.findWithFilters(search, genreId, minPrice, maxPrice);

        Comparator<Game> comparator = switch (sortOrder != null ? sortOrder : "") {
            case "price_desc" -> Comparator.comparing(Game::getPrice).reversed();
            case "price_asc"  -> Comparator.comparing(Game::getPrice);
            case "name_desc"  -> Comparator.comparing(Game::getGameName).reversed();
            default           -> Comparator.comparing(Game::getGameName);
        };

        List<Game> result = games.stream().sorted(comparator).toList();
        log.info("Found {} games", result.size());
        return result;
    }

    @Cacheable(value = "game", key = "#id")
    public Game getGameById(Integer id) {
        log.info("Getting game by id: {}", id);
        return gameRepository.findById(id).orElseThrow(() -> {
            log.error("Game not found with id: {}", id);
            return new RuntimeException("Game not found");
        });
    }

    @CacheEvict(value = {"games", "game"}, allEntries = true)
    public Game createGame(Game game) {
        log.info("Creating game: {}", game.getGameName());
        genreRepository.findById(game.getGenre().getGenreId()).orElseThrow(() -> {
            log.error("Genre not found with id: {}", game.getGenre().getGenreId());
            return new RuntimeException("Genre not found");
        });
        Game saved = gameRepository.save(game);
        log.info("Game created with id: {}", saved.getGameId());
        return saved;
    }

    @CacheEvict(value = {"games", "game"}, allEntries = true)
    public Game updateGame(Game game) {
        log.info("Updating game with id: {}", game.getGameId());
        gameRepository.findById(game.getGameId()).orElseThrow(() -> {
            log.error("Game not found with id: {}", game.getGameId());
            return new RuntimeException("Game not found");
        });
        genreRepository.findById(game.getGenre().getGenreId()).orElseThrow(() -> {
            log.error("Genre not found with id: {}", game.getGenre().getGenreId());
            return new RuntimeException("Genre not found");
        });
        Game updated = gameRepository.save(game);
        log.info("Game updated with id: {}", updated.getGameId());
        return updated;
    }

    @CacheEvict(value = {"games", "game"}, allEntries = true)
    public void deleteGame(Integer id) {
        log.info("Deleting game with id: {}", id);
        if (!gameRepository.existsById(id)) {
            log.error("Game not found with id: {}", id);
            throw new RuntimeException("Game not found");
        }
        gameRepository.deleteById(id);
        log.info("Game deleted with id: {}", id);
    }
}
