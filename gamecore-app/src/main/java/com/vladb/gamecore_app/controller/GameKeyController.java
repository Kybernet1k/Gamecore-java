package com.vladb.gamecore_app.controller;

import com.vladb.gamecore_app.dto.GameKeyRequest;
import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.entity.GameKey;
import com.vladb.gamecore_app.service.GameKeyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game-keys")
@RequiredArgsConstructor
@Tag(name = "Game Keys", description = "Game keys management")
public class GameKeyController {
    private final GameKeyService gameKeyService;

    @Operation(summary = "Get all keys", description = "Supports filtering by game name")
    @GetMapping
    public List<GameKey> getAll(@RequestParam(required = false) String  searchGame) {
        return gameKeyService.getAll(searchGame);
    }


    @Operation(summary = "Get key by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Key found"),
            @ApiResponse(responseCode = "404", description = "Key not found")
    })
    @GetMapping("/{id}")
    public GameKey getById(@PathVariable Integer id) {
        return gameKeyService.getById(id);
    }

    @Operation(summary = "Add new key", description = "Available for Manager and Admin only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Key created"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Game not found")
    })
    @PostMapping
    public GameKey create(@Valid @RequestBody GameKeyRequest request) {
        GameKey gameKey = new GameKey();
        gameKey.setKeyValue(request.keyValue());

        Game game = new Game();
        game.setGameId(request.gameId());
        gameKey.setGame(game);

        return gameKeyService.create(gameKey);
    }

    @Operation(summary = "Delete key", description = "Available for Admin only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Key deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Key not found")
    })
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Integer id) {
        gameKeyService.delete(id);
    }
}
