package com.example.taskmanager.controller;

import com.example.taskmanager.config.JwtAuthFilter;
import com.example.taskmanager.config.JwtUtil;
import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.ProjectDTO;
import com.example.taskmanager.service.ProjectService;
import com.example.taskmanager.service.TaskService;
import com.example.taskmanager.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for the ProjectController.
 */
@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Mock all service dependencies for the controller
    @MockBean
    private ProjectService projectService;
    @MockBean
    private TaskService taskService;
    
    // We also need to mock UserDetailsService, which is our UserService
    @MockBean
    private UserService userService;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private JwtUtil jwtUtil;

    private CreateProjectRequest createProjectRequest;
    private ProjectDTO projectDTO;

    @BeforeEach
    void setUp() {
        createProjectRequest = CreateProjectRequest.builder()
                .name("Test Project")
                .description("A test project description.")
                .build();

        projectDTO = ProjectDTO.builder()
                .id(1L)
                .name("Test Project")
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/projects - Authenticated user should create project")
    @WithMockUser(username = "testuser@example.com") // Simulate a logged-in user
    void givenAuthenticatedUser_whenCreateProject_thenReturns201Created() throws Exception {
        // Arrange
        when(projectService.createProject(any(CreateProjectRequest.class), anyString())).thenReturn(projectDTO);

        // Act
        ResultActions response = mockMvc.perform(post("/api/v1/projects")
                .with(csrf()) // Include CSRF token for POST request
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createProjectRequest)));

        // Assert
        response.andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(projectDTO.getName()));
    }
    
    @Test
    @DisplayName("POST /api/v1/projects - Unauthenticated user should fail")
    void givenUnauthenticatedUser_whenCreateProject_thenReturns401Unauthorized() throws Exception {
        // Arrange (No @WithMockUser)
        
        // Act
        ResultActions response = mockMvc.perform(post("/api/v1/projects")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createProjectRequest)));

        // Assert
        response.andExpect(status().isUnauthorized());
    }
    
    @Test
    @DisplayName("DELETE /api/v1/projects/{id} - User with USER role should be forbidden")
    @WithMockUser(username = "testuser@example.com", roles = "USER")
    void givenUserWithUserRole_whenDeleteProject_thenReturns403Forbidden() throws Exception {
        // Arrange
        // For this security test, we don't even need to mock the service behavior.
        // The @PreAuthorize annotation is evaluated before the method is called.
        // We set isOwner to false to ensure only the role is being tested.
        when(projectService.isOwner(anyLong(), anyString())).thenReturn(false);

        // Act
        ResultActions response = mockMvc.perform(delete("/api/v1/projects/1")
                .with(csrf()));

        // Assert
        response.andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/v1/projects/{id} - User with ADMIN role should succeed")
    @WithMockUser(username = "admin@example.com", roles = "ADMIN")
    void givenUserWithAdminRole_whenDeleteProject_thenReturns204NoContent() throws Exception {
        // Arrange (No service mock needed for a successful void method call)

        // Act
        ResultActions response = mockMvc.perform(delete("/api/v1/projects/1")
                .with(csrf()));

        // Assert
        response.andExpect(status().isNoContent());
    }
}