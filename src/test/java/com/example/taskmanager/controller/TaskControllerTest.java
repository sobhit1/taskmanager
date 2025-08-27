package com.example.taskmanager.controller;

import com.example.taskmanager.config.JwtAuthFilter;
import com.example.taskmanager.config.JwtUtil;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.service.ProjectService;
import com.example.taskmanager.service.TaskService;
import com.example.taskmanager.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for the TaskController.
 */
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;
    
    // Mock dependencies required by the security layer
    @MockBean
    private ProjectService projectService;
    @MockBean
    private UserService userService;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private JwtUtil jwtUtil;

    private static final long TASK_ID = 1L;

    @Test
    @DisplayName("PATCH /api/v1/tasks/{taskId}/status - Authorized user should update status")
    @WithMockUser(username = "owner@example.com")
    void givenAuthorizedUser_whenUpdateTaskStatus_thenReturns200OK() throws Exception {
        // Arrange
        // Simulate that the security check in the service passes for this user
        when(taskService.isProjectOwnerOfTask(anyLong(), anyString())).thenReturn(true);
        when(taskService.isAssignee(anyLong(), anyString())).thenReturn(false);

        // Act
        ResultActions response = mockMvc.perform(patch("/api/v1/tasks/{taskId}/status", TASK_ID)
                .with(csrf())
                .param("status", TaskStatus.IN_PROGRESS.name()));

        // Assert
        response.andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /api/v1/tasks/{taskId}/status - Unauthorized user should be forbidden")
    @WithMockUser(username = "random@example.com")
    void givenUnauthorizedUser_whenUpdateTaskStatus_thenReturns403Forbidden() throws Exception {
        // Arrange
        // Simulate that the security checks in the service all fail for this user
        when(taskService.isProjectOwnerOfTask(anyLong(), anyString())).thenReturn(false);
        when(taskService.isAssignee(anyLong(), anyString())).thenReturn(false);

        // Act
        ResultActions response = mockMvc.perform(patch("/api/v1/tasks/{taskId}/status", TASK_ID)
                .with(csrf())
                .param("status", TaskStatus.DONE.name()));

        // Assert
        response.andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/v1/tasks/{taskId} - User with USER role should be forbidden")
    @WithMockUser(username = "user@example.com", roles = "USER")
    void givenUserRole_whenDeleteTask_thenReturns403Forbidden() throws Exception {
        // Arrange
        // Simulate that the specific ownership check fails
        when(taskService.isProjectOwnerOfTask(anyLong(), anyString())).thenReturn(false);

        // Act
        ResultActions response = mockMvc.perform(delete("/api/v1/tasks/{taskId}", TASK_ID)
                .with(csrf()));

        // Assert
        response.andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("DELETE /api/v1/tasks/{taskId} - Project owner should succeed")
    @WithMockUser(username = "owner@example.com")
    void givenProjectOwner_whenDeleteTask_thenReturns204NoContent() throws Exception {
        // Arrange
        // Simulate that the ownership check passes
        when(taskService.isProjectOwnerOfTask(anyLong(), anyString())).thenReturn(true);

        // Act
        ResultActions response = mockMvc.perform(delete("/api/v1/tasks/{taskId}", TASK_ID)
                .with(csrf()));

        // Assert
        response.andExpect(status().isNoContent());
    }
}