package com.vladb.gamecore_app;

import com.vladb.gamecore_app.entity.User;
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
class ProfileIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    private User testUser;
    private String token;

    @BeforeEach
    void setUp() throws Exception {
        userRepository.deleteAll();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "profileuser",
                                "email", "profile@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk());

        testUser = userRepository.findByEmail("profile@test.com").orElseThrow();

        token = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "profile@test.com",
                                "password", "password123"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    // Позитивні
    @Test
    void getProfile_Success() throws Exception {
        mockMvc.perform(get("/api/profile/" + testUser.getUserId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("New user"))
                .andExpect(jsonPath("$.avatarPath").value("/img/default.png"));
    }

    @Test
    void updateDescription_Success() throws Exception {
        mockMvc.perform(patch("/api/profile/" + testUser.getUserId() + "/description")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("description", "New description")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("New description"));
    }

    @Test
    void updateEmail_Success() throws Exception {
        mockMvc.perform(patch("/api/profile/" + testUser.getUserId() + "/email")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("email", "newemail@test.com")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("newemail@test.com"));
    }

    @Test
    void updateUsername_Success() throws Exception {
        mockMvc.perform(patch("/api/profile/" + testUser.getUserId() + "/username")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("userName", "newusername")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userName").value("newusername"));
    }

    @Test
    void getUser_Success() throws Exception {
        mockMvc.perform(get("/api/profile/getuser")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("profileuser"))
                .andExpect(jsonPath("$.avatar").exists());
    }

    // Негативні
    @Test
    void getProfile_NotFound_Fail() throws Exception {
        mockMvc.perform(get("/api/profile/99999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProfile_Unauthorized_Fail() throws Exception {
        mockMvc.perform(get("/api/profile/" + testUser.getUserId()))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void getUser_Unauthorized_Fail() throws Exception {
        mockMvc.perform(get("/api/profile/getuser"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void updateDescription_Unauthorized_Fail() throws Exception {
        mockMvc.perform(patch("/api/profile/" + testUser.getUserId() + "/description")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("description", "New description")
                        )))
                .andExpect(status().is4xxClientError());
    }
}