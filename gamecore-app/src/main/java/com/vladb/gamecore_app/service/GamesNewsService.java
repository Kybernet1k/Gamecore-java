package com.vladb.gamecore_app.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class GamesNewsService {

    @Value("${rawg.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<Map<String, String>> getGamesNews() {
        log.info("Fetching game news from RAWG API");
        try {
            String today = LocalDate.now().toString();
            String future = LocalDate.now().plusMonths(3).toString();
            String url = "https://api.rawg.io/api/games?key=" + apiKey +
                    "&dates=" + today + "," + future +
                    "&ordering=-added&page_size=5";

            Map response = restTemplate.getForObject(url, Map.class);
            List<Map> results = (List<Map>) response.get("results");

            List<Map<String, String>> news = results.stream().map(game -> Map.of(
                    "title",       (String) game.get("name"),
                    "url",         "https://rawg.io/games/" + game.get("slug"),
                    "image",       String.valueOf(game.get("background_image")),
                    "publishedAt", String.valueOf(game.get("released")),
                    "rating",      String.valueOf(game.get("rating"))
            )).toList();

            log.info("Successfully fetched {} news items", news.size());
            return news;
        } catch (Exception e) {
            log.error("Failed to fetch game news from RAWG API: {}", e.getMessage());
            return List.of();
        }
    }
}