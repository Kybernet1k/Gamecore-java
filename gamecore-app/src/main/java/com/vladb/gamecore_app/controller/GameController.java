package com.vladb.gamecore_app.controller;

import com.vladb.gamecore_app.dto.GameRequest;
import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.service.GameService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
@Tag(name = "Games", description = "Game catalog management")
public class GameController {
    private final GameService gameService;

    @GetMapping
    @Operation(summary = "Get all games", description = "Supports filtering by name, genre, price and sorting")
    public List<Game> getAllGames(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer genreId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sortOrder) {
        return gameService.getAllGames(search, genreId, minPrice, maxPrice, sortOrder);
    }

    @Operation(summary = "Get game by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game found"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @GetMapping("/{id}")
    public Game getGameById(@PathVariable Integer id) {
        return gameService.getGameById(id);
    }

    @Operation(summary = "Create game", description = "Available for Manager and Admin only")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Game created"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Genre not found")
    })
    @PostMapping
    public Game create(@Valid @RequestBody GameRequest request) {
        return gameService.createGame(toGame(request));
    }

    @Operation(summary = "Update game", description = "Available for Manager and Admin only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game updated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Game or genre not found")
    })
    @PutMapping("/{id}")
    public Game update(@Valid @PathVariable Integer id, @RequestBody GameRequest request) {
        Game game = toGame(request);
        game.setGameId(id);
        return gameService.updateGame(game);
    }

    @Operation(summary = "Delete game", description = "Available for Admin only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Game deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @DeleteMapping("/{id}")
    public void deleteGame(@PathVariable Integer id) {
        gameService.deleteGame(id);
    }

    private Game toGame(GameRequest request) {
        Game game = new Game();
        game.setGameName(request.gameName());
        game.setDescription(request.description());
        game.setPrice(request.price());
        game.setGameImage(request.gameImage());

        Genre genre = new Genre();
        genre.setGenreId(request.genreId());
        game.setGenre(genre);

        return game;
    }
}
