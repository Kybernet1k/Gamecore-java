package com.vladb.gamecore_app.controller;

import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.repository.GameRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping cart management")
public class CartController {

    private final GameRepository gameRepository;

    @Operation(summary = "Add game to cart")
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Integer> body) {
        Integer gameId = body.get("gameId");
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new RuntimeException("Game not found"));

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Гру додано до корзини!",
                "game", Map.of(
                        "gameId", game.getGameId(),
                        "gameName", game.getGameName(),
                        "price", game.getPrice(),
                        "gameImage", game.getGameImage() != null ? game.getGameImage() : "/img/no-image.png"
                )
        ));
    }

    @Operation(summary = "Remove game from cart")
    @PostMapping("/remove")
    public ResponseEntity<?> removeFromCart(@RequestBody Map<String, Integer> body) {
        return ResponseEntity.ok(Map.of("success", true));
    }
}
