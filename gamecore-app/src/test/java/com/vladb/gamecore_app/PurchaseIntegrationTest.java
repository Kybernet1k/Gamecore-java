package com.vladb.gamecore_app;

import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.entity.GameKey;
import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.entity.User;
import com.vladb.gamecore_app.repository.GameKeyRepository;
import com.vladb.gamecore_app.repository.GameRepository;
import com.vladb.gamecore_app.repository.GenreRepository;
import com.vladb.gamecore_app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
class PurchaseIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private GameKeyRepository gameKeyRepository;
    @Autowired
    private UserRepository userRepository;

    private Game testGame;
    private User testUser;
    private String token;

    @BeforeEach
    void setUp() throws Exception {
        gameKeyRepository.deleteAll();
        gameRepository.deleteAll();
        genreRepository.deleteAll();
        userRepository.deleteAll();

        Genre genre = new Genre();
        genre.setGenreName("Action");
        genreRepository.save(genre);

        testGame = new Game();
        testGame.setGameName("Test Game");
        testGame.setPrice(new BigDecimal("499.00"));
        testGame.setGenre(genre);
        gameRepository.save(testGame);

        Map<String, String> registerRequest = Map.of(
                "username", "buyer",
                "email", "buyer@test.com",
                "password", "password123"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk());

        testUser = userRepository.findByEmail("buyer@test.com").orElseThrow();

        token = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "buyer@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    @Test
    void buySingle_Success() throws Exception {
        GameKey key = new GameKey();
        key.setKeyValue("TEST-KEY-1234");
        key.setIsUsed(false);
        key.setGame(testGame);
        gameKeyRepository.save(key);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/purchases/buy/single")
                        .param("userId", String.valueOf(testUser.getUserId()))
                        .param("gameId", String.valueOf(testGame.getGameId()))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameKey").value("TEST-KEY-1234"))
                .andExpect(jsonPath("$.purchasePrice").value(499.00));
    }

    @Test
    void buyCart_Success() throws Exception {
        GameKey key = new GameKey();
        key.setKeyValue("CART-KEY-1234");
        key.setIsUsed(false);
        key.setGame(testGame);
        gameKeyRepository.save(key);

        mockMvc.perform(post("/api/purchases/buy/cart")
                        .param("userId", String.valueOf(testUser.getUserId()))
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                List.of(testGame.getGameId())
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gameKey").value("CART-KEY-1234"));
    }

    @Test
    void getHistory_Success() throws Exception {
        GameKey key = new GameKey();
        key.setKeyValue("HIST-KEY-1234");
        key.setIsUsed(false);
        key.setGame(testGame);
        gameKeyRepository.save(key);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/purchases/buy/single")
                        .param("userId", String.valueOf(testUser.getUserId()))
                        .param("gameId", String.valueOf(testGame.getGameId()))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/purchases/history/" + testUser.getUserId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gameKey").value("HIST-KEY-1234"));
    }

    @Test
    void buySingle_NoKeys_Fail() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/purchases/buy/single")
                        .param("userId", String.valueOf(testUser.getUserId()))
                        .param("gameId", String.valueOf(testGame.getGameId()))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buySingle_GameNotFound_Fail() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/purchases/buy/single")
                        .param("userId", String.valueOf(testUser.getUserId()))
                        .param("gameId", "99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buySingle_Unauthorized_Fail() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/purchases/buy/single")
                        .param("userId", String.valueOf(testUser.getUserId()))
                        .param("gameId", String.valueOf(testGame.getGameId())))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void getHistory_EmptyHistory() throws Exception {
        mockMvc.perform(get("/api/purchases/history/" + testUser.getUserId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}