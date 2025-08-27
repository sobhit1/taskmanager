package com.example.taskmanager.controller;

import com.example.taskmanager.config.JwtAuthFilter;
import com.example.taskmanager.config.JwtUtil;
import com.example.taskmanager.dto.AuthRequest;
import com.example.taskmanager.dto.AuthResponse;
import com.example.taskmanager.dto.RegisterRequest;
import com.example.taskmanager.dto.UserDTO;
import com.example.taskmanager.service.AuthService;
import com.example.taskmanager.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/**
 * Unit tests for the AuthController.
 * Uses @WebMvcTest to test the controller layer in isolation.
 */
@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Mock the service dependency, as we are only testing the controller
    @MockBean
    private AuthService authService;

    private RegisterRequest registerRequest;
    private AuthRequest authRequest;
    private AuthResponse authResponse;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserService userService;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .password("password123")
                .build();

        authRequest = new AuthRequest("test@example.com", "password123");

        UserDTO userDTO = UserDTO.builder().id(1L).email("test@example.com").build();
        authResponse = AuthResponse.builder()
                .accessToken("test-access-token")
                .refreshToken("test-refresh-token")
                .user(userDTO)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/auth/register - Success")
    void givenValidRegisterRequest_whenRegister_thenReturns201Created() throws Exception {
        // Arrange
        when(authService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        // Act
        ResultActions response = mockMvc.perform(post("/api/v1/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));

        // Assert
        response.andExpect(status().isCreated())
                .andExpect(jsonPath("$.access_token").value(authResponse.getAccessToken()))
                .andExpect(jsonPath("$.user.email").value(registerRequest.getEmail()));
    }
    
    @Test
    @DisplayName("POST /api/v1/auth/register - Invalid Email")
    void givenInvalidEmail_whenRegister_thenReturns400BadRequest() throws Exception {
        // Arrange
        registerRequest.setEmail("invalid-email");

        // Act
        ResultActions response = mockMvc.perform(post("/api/v1/auth/register")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)));
        
        // Assert
        response.andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - Success")
    void givenValidAuthRequest_whenLogin_thenReturns200OK() throws Exception {
        // Arrange
        when(authService.login(any(AuthRequest.class))).thenReturn(authResponse);

        // Act
        ResultActions response = mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)));

        // Assert
        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.access_token").value(authResponse.getAccessToken()));
    }
    
    @Test
    @DisplayName("POST /api/v1/auth/login - Blank Password")
    void givenBlankPassword_whenLogin_thenReturns400BadRequest() throws Exception {
        // Arrange
        authRequest.setPassword("");

        // Act
        ResultActions response = mockMvc.perform(post("/api/v1/auth/login")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)));
        
        // Assert
        response.andExpect(status().isBadRequest());
    }
}