package com.example.taskmanager.controller;

import com.example.taskmanager.config.JwtAuthFilter;
import com.example.taskmanager.config.JwtUtil;
import com.example.taskmanager.dto.UserDTO;
import com.example.taskmanager.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for the UserController.
 */
@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService; // This is also the UserDetailsService

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("GET /api/v1/users/me - Authenticated user should get their own profile")
    @WithMockUser(username = "testuser@example.com", roles = "USER")
    void givenAuthenticatedUser_whenGetMe_thenReturns200OK() throws Exception {
        // Arrange
        UserDTO userDTO = UserDTO.builder().id(1L).email("testuser@example.com").build();
        when(userService.findUserByEmail(anyString())).thenReturn(userDTO);

        // Act
        ResultActions response = mockMvc.perform(get("/api/v1/users/me"));

        // Assert
        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("testuser@example.com"));
    }

    @Test
    @DisplayName("GET /api/v1/users - User with USER role should be forbidden")
    @WithMockUser(roles = "USER")
    void givenUserRole_whenGetAllUsers_thenReturns403Forbidden() throws Exception {
        // Arrange (No mocking needed as security is checked before the method runs)

        // Act
        ResultActions response = mockMvc.perform(get("/api/v1/users"));

        // Assert
        response.andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/v1/users - User with ADMIN role should succeed")
    @WithMockUser(roles = "ADMIN")
    void givenAdminRole_whenGetAllUsers_thenReturns200OK() throws Exception {
        // Arrange (Can mock service if you want to test the response body)

        // Act
        ResultActions response = mockMvc.perform(get("/api/v1/users"));

        // Assert
        response.andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /api/v1/users/me - Unauthenticated user should be unauthorized")
    void givenUnauthenticatedUser_whenGetMe_thenReturns401Unauthorized() throws Exception {
        // Arrange (No @WithMockUser)

        // Act
        ResultActions response = mockMvc.perform(get("/api/v1/users/me"));

        // Assert
        response.andExpect(status().isUnauthorized());
    }
}