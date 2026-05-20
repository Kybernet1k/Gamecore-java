package com.vladb.gamecore_app;

import com.vladb.gamecore_app.entity.Genre;
import com.vladb.gamecore_app.entity.User;
import com.vladb.gamecore_app.repository.GenreRepository;
import com.vladb.gamecore_app.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
class GenreIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private UserRepository userRepository;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws Exception {
        genreRepository.deleteAll();
        userRepository.deleteAll();

        // Реєструємо Admin
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "email", "admin@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk());

        // Змінюємо роль на Admin напряму в БД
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

        // Реєструємо звичайного User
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
    void getAll_Success() throws Exception {
        Genre genre = new Genre();
        genre.setGenreName("Action");
        genreRepository.save(genre);

        mockMvc.perform(get("/api/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].genreName").value("Action"));
    }

    @Test
    void create_AsAdmin_Success() throws Exception {
        mockMvc.perform(post("/api/genres")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("genreName", "RPG")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genreName").value("RPG"));
    }

    @Test
    void delete_AsAdmin_Success() throws Exception {
        Genre genre = new Genre();
        genre.setGenreName("ToDelete");
        genreRepository.save(genre);

        mockMvc.perform(delete("/api/genres/" + genre.getGenreId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void update_AsAdmin_Success() throws Exception {
        Genre genre = new Genre();
        genre.setGenreName("OldName");
        genreRepository.save(genre);

        mockMvc.perform(put("/api/genres/" + genre.getGenreId())
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("genreName", "NewName")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genreName").value("NewName"));
    }

    // Негативні
    @Test
    void create_AsUser_Forbidden() throws Exception {
        mockMvc.perform(post("/api/genres")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("genreName", "RPG")
                        )))
                .andExpect(status().isForbidden());
    }

    @Test
    void create_Unauthorized_Fail() throws Exception {
        mockMvc.perform(post("/api/genres")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("genreName", "RPG")
                        )))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void create_DuplicateName_Fail() throws Exception {
        Genre genre = new Genre();
        genre.setGenreName("Action");
        genreRepository.save(genre);

        mockMvc.perform(post("/api/genres")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("genreName", "Action")
                        )))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_AsUser_Forbidden() throws Exception {
        Genre genre = new Genre();
        genre.setGenreName("Action");
        genreRepository.save(genre);

        mockMvc.perform(delete("/api/genres/" + genre.getGenreId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_NotFound_Fail() throws Exception {
        mockMvc.perform(delete("/api/genres/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }
}