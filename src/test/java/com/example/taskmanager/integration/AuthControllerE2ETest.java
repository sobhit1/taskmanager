package com.example.taskmanager.integration;

import com.example.taskmanager.dto.AuthRequest;
import com.example.taskmanager.dto.RegisterRequest;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-End integration tests for the authentication flow.
 * Uses @SpringBootTest to run the full application.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@Transactional // Rollback database changes after each test
@ActiveProfiles("test") // Optional: use a separate test profile/database
class AuthControllerE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("User Registration and Login E2E Flow")
    void shouldRegisterUserAndThenAllowLogin() throws Exception {
        // --- Step 1: Register a new user ---
        RegisterRequest registerRequest = RegisterRequest.builder()
                .firstName("E2E")
                .lastName("Tester")
                .email("e2e.tester@example.com")
                .password("Password123!")
                .build();

        ResultActions registerResponse = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // Assert registration was successful
        registerResponse.andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.email").value(registerRequest.getEmail()))
                .andExpect(jsonPath("$.access_token").isNotEmpty());

        // Verify user was actually saved to the database
        User savedUser = userRepository.findByEmail(registerRequest.getEmail()).orElseThrow();
        assertThat(savedUser.getFirstName()).isEqualTo(registerRequest.getFirstName());


        // --- Step 2: Login with the new user's credentials ---
        AuthRequest authRequest = new AuthRequest(registerRequest.getEmail(), registerRequest.getPassword());

        ResultActions loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)));

        // Assert login was successful
        loginResponse.andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value(authRequest.getEmail()))
                .andExpect(jsonPath("$.access_token").isNotEmpty());
    }

    @Test
    @DisplayName("Register with duplicate email should fail")
    void givenUserExists_whenRegisteringWithSameEmail_shouldReturn409Conflict() throws Exception {
        // --- Step 1: Create the initial user ---
        // (This happens in a separate transaction that gets rolled back)
        RegisterRequest registerRequest = RegisterRequest.builder()
                .firstName("Existing")
                .lastName("User")
                .email("existing.user@example.com")
                .password("Password123!")
                .build();
        
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // --- Step 2: Attempt to register again with the same email ---
        RegisterRequest duplicateRequest = RegisterRequest.builder()
                .firstName("Duplicate")
                .lastName("User")
                .email("existing.user@example.com")
                .password("AnotherPassword456!")
                .build();
        
        ResultActions duplicateResponse = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicateRequest)));
        
        // Assert that the request fails with a 409 Conflict status
        duplicateResponse.andExpect(status().isConflict());
    }
}