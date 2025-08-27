package com.example.taskmanager.controller;

import com.example.taskmanager.config.JwtAuthFilter;
import com.example.taskmanager.config.JwtUtil;
import com.example.taskmanager.dto.CreateSubtaskRequest;
import com.example.taskmanager.dto.SubtaskDTO;
import com.example.taskmanager.service.SubtaskService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for the SubtaskController.
 */
@WebMvcTest(SubtaskController.class)
class SubtaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SubtaskService subtaskService;
    
    // These are dependencies of the security layer and need to be mocked
    @MockBean
    private TaskService taskService;
    @MockBean
    private UserService userService;

    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @MockBean
    private JwtUtil jwtUtil;

    private CreateSubtaskRequest createSubtaskRequest;
    private SubtaskDTO subtaskDTO;
    private static final long PARENT_TASK_ID = 1L;

    @BeforeEach
    void setUp() {
        createSubtaskRequest = CreateSubtaskRequest.builder()
                .title("New test subtask")
                .build();

        subtaskDTO = SubtaskDTO.builder()
                .id(10L)
                .title("New test subtask")
                .parentTaskId(PARENT_TASK_ID)
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/tasks/{taskId}/subtasks - Authorized user should create subtask")
    @WithMockUser(username = "owner@example.com")
    void givenAuthorizedUser_whenCreateSubtask_thenReturns201Created() throws Exception {
        // Arrange
        // Simulate that the security check in the service passes for this user
        when(taskService.isProjectOwnerOfTask(anyLong(), anyString())).thenReturn(true);
        when(subtaskService.createSubtask(anyLong(), any(CreateSubtaskRequest.class))).thenReturn(subtaskDTO);

        // Act
        ResultActions response = mockMvc.perform(post("/api/v1/tasks/{taskId}/subtasks", PARENT_TASK_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createSubtaskRequest)));

        // Assert
        response.andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value(createSubtaskRequest.getTitle()));
    }

    @Test
    @DisplayName("POST /api/v1/tasks/{taskId}/subtasks - Unauthorized user should be forbidden")
    @WithMockUser(username = "randomuser@example.com")
    void givenUnauthorizedUser_whenCreateSubtask_thenReturns403Forbidden() throws Exception {
        // Arrange
        // Simulate that the security check in the service fails for this user
        when(taskService.isProjectOwnerOfTask(anyLong(), anyString())).thenReturn(false);

        // Act
        ResultActions response = mockMvc.perform(post("/api/v1/tasks/{taskId}/subtasks", PARENT_TASK_ID)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createSubtaskRequest)));

        // Assert
        response.andExpect(status().isForbidden());
    }
}