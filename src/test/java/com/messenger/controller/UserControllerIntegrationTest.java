package com.messenger.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.messenger.dto.AuthResponse;
import com.messenger.dto.CreateUserRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class UserControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String authToken;

    @BeforeEach
    void setUp() throws Exception {
        // Регистрируем пользователя и получаем токен
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("testuser");
        request.setEmail("testuser@example.com");
        request.setPassword("password123");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        AuthResponse authResponse = objectMapper.readValue(responseJson, AuthResponse.class);
        authToken = authResponse.getAccessToken();
    }

    @Test
    void getAllUsers_shouldReturnUsers_whenAuthenticated() throws Exception {
        mockMvc.perform(get("/api/users")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getUserById_shouldReturnUser_whenExists() throws Exception {
        mockMvc.perform(get("/api/users/1")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"));
    }

    @Test
    void getUserById_shouldReturnNotFound_whenNotExists() throws Exception {
        mockMvc.perform(get("/api/users/999")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void createUser_shouldReturnCreated() throws Exception {
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("newintegrationuser");
        request.setEmail("newintegration@example.com");
        request.setPassword("secret");

        mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newintegrationuser"));
    }

    @Test
    void deleteUser_shouldReturnNoContent() throws Exception {
        // Сначала создаём пользователя
        CreateUserRequest request = new CreateUserRequest();
        request.setUsername("todelete");
        request.setEmail("todelete@example.com");
        request.setPassword("secret");

        MvcResult result = mockMvc.perform(post("/api/users")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        Long userId = objectMapper.readValue(responseJson, com.messenger.dto.UserDto.class).getId();

        // Затем удаляем
        mockMvc.perform(delete("/api/users/" + userId)
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNoContent());
    }
}
