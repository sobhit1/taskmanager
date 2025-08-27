package com.example.taskmanager.integration;

import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.Role;
import com.example.taskmanager.entity.RoleName;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.repository.RoleRepository;
import com.example.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Security-focused integration tests for Project endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class ProjectSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ProjectRepository projectRepository;

    private User projectOwner;
    private User anotherUser;
    private Project project;

    @BeforeEach
    void setUp() {
        // --- Create and save required roles and users ---
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.ROLE_USER).build()));

        projectOwner = User.builder()
                .firstName("Owner")
                .lastName("User")
                .email("project.owner@example.com")
                .password("password") // Password doesn't matter for @WithUserDetails
                .role(userRole)
                .build();
        userRepository.save(projectOwner);

        anotherUser = User.builder()
                .firstName("Another")
                .lastName("User")
                .email("another.user@example.com")
                .password("password")
                .role(userRole)
                .build();
        userRepository.save(anotherUser);

        // --- Create a project owned by 'projectOwner' ---
        project = Project.builder()
                .name("Owner's Project")
                .owner(projectOwner)
                .build();
        projectRepository.save(project);
    }

    @Test
    @DisplayName("Project owner should be able to get their own project (HTTP 200)")
    @WithUserDetails("project.owner@example.com") // Perform request as this user
    void givenUserIsOwner_whenGetProjectById_thenReturns200OK() throws Exception {
        // Act
        ResultActions response = mockMvc.perform(get("/api/v1/projects/{projectId}", project.getId()));

        // Assert
        response.andExpect(status().isOk());
    }

    @Test
    @DisplayName("A different user should NOT be able to get another user's project (HTTP 403)")
    @WithUserDetails("another.user@example.com") // Perform request as this user
    void givenUserIsNotOwner_whenGetProjectById_thenReturns403Forbidden() throws Exception {
        // Act
        ResultActions response = mockMvc.perform(get("/api/v1/projects/{projectId}", project.getId()));

        // Assert
        response.andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Project owner should be able to delete their own project (HTTP 204)")
    @WithUserDetails("project.owner@example.com")
    void givenUserIsOwner_whenDeleteProject_thenReturns204NoContent() throws Exception {
        // Act
        ResultActions response = mockMvc.perform(delete("/api/v1/projects/{projectId}", project.getId())
                .with(csrf()));

        // Assert
        response.andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("A different user should NOT be able to delete another user's project (HTTP 403)")
    @WithUserDetails("another.user@example.com")
    void givenUserIsNotOwner_whenDeleteProject_thenReturns403Forbidden() throws Exception {
        // Act
        ResultActions response = mockMvc.perform(delete("/api/v1/projects/{projectId}", project.getId())
                .with(csrf()));

        // Assert
        response.andExpect(status().isForbidden());
    }
}