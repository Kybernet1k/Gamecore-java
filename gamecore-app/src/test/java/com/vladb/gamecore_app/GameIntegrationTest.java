package com.vladb.gamecore_app;

import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.repository.GameRepository;
import com.vladb.gamecore_app.repository.GenreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.math.BigDecimal;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
class GameIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private GameRepository gameRepository;

    private Genre testGenre;
    private Game testGame;

    @BeforeEach
    void setUp() {
        gameRepository.deleteAll();
        genreRepository.deleteAll();

        testGenre = new Genre();
        testGenre.setGenreName("Action");
        genreRepository.save(testGenre);

        testGame = new Game();
        testGame.setGameName("Test Game");
        testGame.setDescription("Test Description");
        testGame.setPrice(new BigDecimal("499.00"));
        testGame.setGenre(testGenre);
        gameRepository.save(testGame);
    }

    // Позитивні
    @Test
    void getAll_Success() throws Exception {
        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gameName").value("Test Game"));
    }

    @Test
    void getById_Success() throws Exception {
        mockMvc.perform(get("/api/games/" + testGame.getGameId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameName").value("Test Game"))
                .andExpect(jsonPath("$.price").value(499.00));
    }

    @Test
    void filterBySearch_Success() throws Exception {
        mockMvc.perform(get("/api/games?search=Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].gameName").value("Test Game"));
    }

    @Test
    void filterByGenre_Success() throws Exception {
        mockMvc.perform(get("/api/games?genreId=" + testGenre.getGenreId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].genre.genreName").value("Action"));
    }

    @Test
    void filterByPrice_Success() throws Exception {
        mockMvc.perform(get("/api/games?minPrice=100&maxPrice=600"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gameName").value("Test Game"));
    }

    // Негативні
    @Test
    void getById_NotFound_Fail() throws Exception {
        mockMvc.perform(get("/api/games/99999"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void filterBySearch_NoResults() throws Exception {
        mockMvc.perform(get("/api/games?search=NonExistentGame"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void filterByPrice_NoResults() throws Exception {
        mockMvc.perform(get("/api/games?minPrice=1000&maxPrice=2000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
