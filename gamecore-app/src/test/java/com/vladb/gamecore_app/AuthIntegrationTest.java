package com.vladb.gamecore_app;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@Testcontainers
class AuthIntegrationTest extends BaseIntegrationTest {

    @Test
    void register_Success() throws Exception {
        Map<String, String> request = Map.of(
                "username", "testuser",
                "email", "test@test.com",
                "password", "password123"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("User registered successfully"));
    }

    @Test
    void register_EmailAlreadyExists_Fail() throws Exception {
        Map<String, String> request = Map.of(
                "username", "testuser",
                "email", "duplicate@test.com",
                "password", "password123"
        );

        // Перша реєстрація
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Друга реєстрація з тим самим email
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void register_UsernameAlreadyExists_Fail() throws Exception {
        Map<String, String> firstRequest = Map.of(
                "username", "sameuser",
                "email", "first@test.com",
                "password", "password123"
        );

        Map<String, String> secondRequest = Map.of(
                "username", "sameuser",
                "email", "second@test.com",
                "password", "password123"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstRequest)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_Success() throws Exception {
        // Спочатку реєструємо
        Map<String, String> registerRequest = Map.of(
                "username", "loginuser",
                "email", "login@test.com",
                "password", "password123"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk());

        // Потім логінимось
        Map<String, String> loginRequest = Map.of(
                "email", "login@test.com",
                "password", "password123"
        );

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(""))); // токен не порожній
    }

    @Test
    void login_WrongPassword_Fail() throws Exception {
        Map<String, String> registerRequest = Map.of(
                "username", "wrongpass",
                "email", "wrongpass@test.com",
                "password", "password123"
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk());

        Map<String, String> loginRequest = Map.of(
                "email", "wrongpass@test.com",
                "password", "wrongpassword"
        );

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void login_UserNotFound_Fail() throws Exception {
        Map<String, String> loginRequest = Map.of(
                "email", "notexist@test.com",
                "password", "password123"
        );

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().is4xxClientError());
    }
}
