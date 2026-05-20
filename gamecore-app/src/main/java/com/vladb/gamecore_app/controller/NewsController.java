package com.vladb.gamecore_app.controller;

import com.vladb.gamecore_app.service.GamesNewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
@Tag(name = "News", description = "Game news from external API")
public class NewsController {
    private final GamesNewsService gamesNewsService;

    @Operation(summary = "Get game news", description = "Returns latest upcoming games from RAWG API")
    @ApiResponse(responseCode = "200", description = "News fetched successfully")
    @GetMapping
    public List<Map<String, String>> getNews() {
        return gamesNewsService.getGamesNews();
    }
}