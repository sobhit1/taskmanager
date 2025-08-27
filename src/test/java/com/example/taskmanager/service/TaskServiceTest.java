package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateTaskRequest;
import com.example.taskmanager.dto.TaskDTO;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.util.MapperUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the TaskService.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MapperUtil mapperUtil;

    @InjectMocks
    private TaskService taskService;

    private User projectOwner;
    private User assignee;
    private Project project;
    private Task task;
    private TaskDTO taskDTO;
    private CreateTaskRequest createTaskRequest;

    @BeforeEach
    void setUp() {
        projectOwner = User.builder().id(1L).email("owner@example.com").build();
        assignee = User.builder().id(2L).email("assignee@example.com").build();

        project = Project.builder().id(10L).owner(projectOwner).build();

        createTaskRequest = CreateTaskRequest.builder().title("New Task").build();

        task = Task.builder()
                .id(100L)
                .title("New Task")
                .project(project)
                .assignee(assignee)
                .build();
        
        taskDTO = TaskDTO.builder().id(100L).title("New Task").build();
    }

    @Test
    @DisplayName("createTask should save and return TaskDTO when project exists")
    void createTask_whenProjectExists_shouldSaveAndReturnTaskDTO() {
        // Arrange
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(taskRepository.save(any(Task.class))).thenReturn(task);
        when(mapperUtil.toTaskDTO(task)).thenReturn(taskDTO);

        // Act
        TaskDTO result = taskService.createTask(project.getId(), createTaskRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo(createTaskRequest.getTitle());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("createTask should throw ResourceNotFoundException when project does not exist")
    void createTask_whenProjectDoesNotExist_shouldThrowResourceNotFoundException() {
        // Arrange
        when(projectRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> taskService.createTask(99L, createTaskRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Project not found with id : '99'");
    }

    @Test
    @DisplayName("assignTaskToUser should update task with assignee")
    void assignTaskToUser_whenTaskAndUserExist_shouldUpdateAssignee() {
        // Arrange
        Task unassignedTask = Task.builder().id(101L).project(project).build();
        when(taskRepository.findById(unassignedTask.getId())).thenReturn(Optional.of(unassignedTask));
        when(userRepository.findById(assignee.getId())).thenReturn(Optional.of(assignee));
        when(taskRepository.save(any(Task.class))).thenReturn(unassignedTask); // Save returns the modified task
        when(mapperUtil.toTaskDTO(any(Task.class))).thenReturn(taskDTO);

        // Act
        taskService.assignTaskToUser(unassignedTask.getId(), assignee.getId());

        // Assert
        verify(taskRepository, times(1)).save(unassignedTask);
        assertThat(unassignedTask.getAssignee()).isEqualTo(assignee);
    }

    @Test
    @DisplayName("isProjectOwnerOfTask should return true for the project owner")
    void isProjectOwnerOfTask_whenUserIsOwner_shouldReturnTrue() {
        // Arrange
        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));

        // Act
        boolean result = taskService.isProjectOwnerOfTask(task.getId(), projectOwner.getEmail());

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("isAssignee should return true for the assigned user")
    void isAssignee_whenUserIsAssignee_shouldReturnTrue() {
        // Arrange
        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));

        // Act
        boolean result = taskService.isAssignee(task.getId(), assignee.getEmail());

        // Assert
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("isAssignee should return false when task has no assignee")
    void isAssignee_whenTaskUnassigned_shouldReturnFalse() {
        // Arrange
        task.setAssignee(null);
        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));

        // Act
        boolean result = taskService.isAssignee(task.getId(), "any@email.com");

        // Assert
        assertThat(result).isFalse();
    }
}