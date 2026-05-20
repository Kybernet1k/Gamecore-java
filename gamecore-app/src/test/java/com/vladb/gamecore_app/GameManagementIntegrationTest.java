package com.vladb.gamecore_app;


import com.vladb.gamecore_app.entity.Game;
import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.repository.GameRepository;
import com.vladb.gamecore_app.repository.GenreRepository;
import com.vladb.gamecore_app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.testcontainers.junit.jupiter.Testcontainers;
import com.vladb.gamecore_app.entity.User;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
class GameManagementIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private UserRepository userRepository;

    private Genre testGenre;
    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws Exception {
        gameRepository.deleteAll();
        genreRepository.deleteAll();
        userRepository.deleteAll();

        testGenre = new Genre();
        testGenre.setGenreName("Action");
        genreRepository.save(testGenre);

        // Admin
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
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
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "admin@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        // User
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "user",
                                "email", "user@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk());

        userToken = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "user@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    // Позитивні
    @Test
    void create_AsAdmin_Success() throws Exception {
        mockMvc.perform(post("/api/games")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "gameName", "Test Game",
                                "description", "Test Description",
                                "price", 499.00,
                                "genreId", testGenre.getGenreId()
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameName").value("Test Game"))
                .andExpect(jsonPath("$.price").value(499.00));
    }

    @Test
    void update_AsAdmin_Success() throws Exception {
        Game game = new Game();
        game.setGameName("Old Name");
        game.setPrice(new BigDecimal("299.00"));
        game.setGenre(testGenre);
        gameRepository.save(game);

        mockMvc.perform(put("/api/games/" + game.getGameId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "gameName", "New Name",
                                "description", "New Description",
                                "price", 599.00,
                                "genreId", testGenre.getGenreId()
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameName").value("New Name"))
                .andExpect(jsonPath("$.price").value(599.00));
    }

    @Test
    void delete_AsAdmin_Success() throws Exception {
        Game game = new Game();
        game.setGameName("To Delete");
        game.setPrice(new BigDecimal("299.00"));
        game.setGenre(testGenre);
        gameRepository.save(game);

        mockMvc.perform(delete("/api/games/" + game.getGameId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    // Негативні
    @Test
    void create_AsUser_Forbidden() throws Exception {
        mockMvc.perform(post("/api/games")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "gameName", "Test Game",
                                "description", "Test",
                                "price", 499.00,
                                "genreId", testGenre.getGenreId()
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_Unauthorized_Fail() throws Exception {
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "gameName", "Test Game",
                                "description", "Test",
                                "price", 499.00,
                                "genreId", testGenre.getGenreId()
                        ))))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void create_GenreNotFound_Fail() throws Exception {
        mockMvc.perform(post("/api/games")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "gameName", "Test Game",
                                "description", "Test",
                                "price", 499.00,
                                "genreId", 99999
                        ))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_AsUser_Forbidden() throws Exception {
        Game game = new Game();
        game.setGameName("Test");
        game.setPrice(new BigDecimal("299.00"));
        game.setGenre(testGenre);
        gameRepository.save(game);

        mockMvc.perform(put("/api/games/" + game.getGameId())
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "gameName", "New Name",
                                "description", "New",
                                "price", 599.00,
                                "genreId", testGenre.getGenreId()
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_AsUser_Forbidden() throws Exception {
        Game game = new Game();
        game.setGameName("Test");
        game.setPrice(new BigDecimal("299.00"));
        game.setGenre(testGenre);
        gameRepository.save(game);

        mockMvc.perform(delete("/api/games/" + game.getGameId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_NotFound_Fail() throws Exception {
        mockMvc.perform(delete("/api/games/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }
}