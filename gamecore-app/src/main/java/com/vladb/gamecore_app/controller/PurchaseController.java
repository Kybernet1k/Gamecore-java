package com.vladb.gamecore_app.controller;

import com.vladb.gamecore_app.entity.Purchase;
import com.vladb.gamecore_app.service.PurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
@Tag(name = "Purchases", description = "Game purchasing and history")
public class PurchaseController {
    private final PurchaseService purchaseService;

    @Operation(summary = "Get purchase history", description = "Returns all purchases for specific user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "History found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/history/{userId}")
    public List<Purchase> getHistory(@PathVariable Integer userId) {
        return purchaseService.getHistory(userId);
    }

    @Operation(summary = "Buy single game", description = "Purchase one game and receive a key")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Purchase successful"),
            @ApiResponse(responseCode = "400", description = "No available keys for this game"),
            @ApiResponse(responseCode = "404", description = "Game or user not found")
    })
    @PostMapping("/buy/single")
    public Purchase buySingle(@RequestParam Integer userId, @RequestParam Integer gameId) {
        return purchaseService.buySingle(userId, gameId);
    }

    @Operation(summary = "Buy cart", description = "Purchase multiple games at once")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All purchases successful"),
            @ApiResponse(responseCode = "400", description = "No available keys for one of the games"),
            @ApiResponse(responseCode = "404", description = "Game or user not found")
    })
    @PostMapping("/buy/cart")
    public List<Purchase> buyCart(@RequestParam Integer userId, @RequestBody List<Integer> gameIds) {
        return purchaseService.buyCart(userId, gameIds);
    }
}
