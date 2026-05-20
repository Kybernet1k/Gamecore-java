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
import org.testcontainers.junit.jupiter.Testcontainers;
import java.math.BigDecimal;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
class GameKeyIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private GameKeyRepository gameKeyRepository;
    @Autowired
    private UserRepository userRepository;

    private Game testGame;
    private String adminToken;
    private String userToken;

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

        // Admin
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .contentType(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "email", "admin@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk());

        User admin = userRepository.findByEmail("admin@test.com").orElseThrow();
        admin.setRoleName("Admin");
        userRepository.save(admin);

        adminToken = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .contentType(objectMapper.writeValueAsString(Map.of(
                                "email", "admin@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // User
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .contentType(objectMapper.writeValueAsString(Map.of(
                                "username", "user",
                                "email", "user@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk());

        userToken = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .contentType(objectMapper.writeValueAsString(Map.of(
                                "email", "user@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    // Позитивні
    @Test
    void create_AsAdmin_Success() throws Exception {
        mockMvc.perform(post("/api/game-keys")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "keyValue", "TEST-KEY-1234",
                                "gameId", testGame.getGameId()
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keyValue").value("TEST-KEY-1234"))
                .andExpect(jsonPath("$.isUsed").value(false));
    }

    @Test
    void getAll_AsAdmin_Success() throws Exception {
        GameKey key = new GameKey();
        key.setKeyValue("TEST-KEY-1234");
        key.setIsUsed(false);
        key.setGame(testGame);
        gameKeyRepository.save(key);

        mockMvc.perform(get("/api/game-keys")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].keyValue").value("TEST-KEY-1234"));
    }

    @Test
    void getById_AsAdmin_Success() throws Exception {
        GameKey key = new GameKey();
        key.setKeyValue("TEST-KEY-5678");
        key.setIsUsed(false);
        key.setGame(testGame);
        gameKeyRepository.save(key);

        mockMvc.perform(get("/api/game-keys/" + key.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keyValue").value("TEST-KEY-5678"));
    }

    @Test
    void delete_AsAdmin_Success() throws Exception {
        GameKey key = new GameKey();
        key.setKeyValue("TO-DELETE-KEY");
        key.setIsUsed(false);
        key.setGame(testGame);
        gameKeyRepository.save(key);

        mockMvc.perform(delete("/api/game-keys/" + key.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void filterByGame_AsAdmin_Success() throws Exception {
        GameKey key = new GameKey();
        key.setKeyValue("FILTER-KEY");
        key.setIsUsed(false);
        key.setGame(testGame);
        gameKeyRepository.save(key);

        mockMvc.perform(get("/api/game-keys?searchGame=Test Game")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].keyValue").value("FILTER-KEY"));
    }

    // ❌ Негативні
    @Test
    void create_AsUser_Forbidden() throws Exception {
        mockMvc.perform(post("/api/game-keys")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "keyValue", "TEST-KEY-1234",
                                "gameId", testGame.getGameId()
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_Unauthorized_Fail() throws Exception {
        mockMvc.perform(post("/api/game-keys")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "keyValue", "TEST-KEY-1234",
                                "gameId", testGame.getGameId()
                        ))))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void create_GameNotFound_Fail() throws Exception {
        mockMvc.perform(post("/api/game-keys")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "keyValue", "TEST-KEY-1234",
                                "gameId", 99999
                        ))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAll_AsUser_Forbidden() throws Exception {
        mockMvc.perform(get("/api/game-keys")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_AsUser_Forbidden() throws Exception {
        GameKey key = new GameKey();
        key.setKeyValue("TEST-KEY");
        key.setIsUsed(false);
        key.setGame(testGame);
        gameKeyRepository.save(key);

        mockMvc.perform(delete("/api/game-keys/" + key.getId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_NotFound_Fail() throws Exception {
        mockMvc.perform(delete("/api/game-keys/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }
}