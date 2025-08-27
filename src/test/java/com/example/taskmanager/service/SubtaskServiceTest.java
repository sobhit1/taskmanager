package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateSubtaskRequest;
import com.example.taskmanager.dto.SubtaskDTO;
import com.example.taskmanager.entity.*;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.SubtaskRepository;
import com.example.taskmanager.repository.TaskRepository;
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
 * Unit tests for the SubtaskService.
 */
@ExtendWith(MockitoExtension.class)
class SubtaskServiceTest {

    @Mock
    private SubtaskRepository subtaskRepository;
    @Mock
    private TaskRepository taskRepository;
    @Mock
    private MapperUtil mapperUtil;

    @InjectMocks
    private SubtaskService subtaskService;

    private User projectOwner;
    private Project project;
    private Task parentTask;
    private Subtask subtask;
    private SubtaskDTO subtaskDTO;
    private CreateSubtaskRequest createSubtaskRequest;

    @BeforeEach
    void setUp() {
        projectOwner = User.builder().id(1L).email("owner@example.com").build();
        project = Project.builder().id(10L).owner(projectOwner).build();
        parentTask = Task.builder().id(100L).project(project).build();
        createSubtaskRequest = CreateSubtaskRequest.builder().title("New Subtask").build();

        subtask = Subtask.builder()
                .id(1000L)
                .title("New Subtask")
                .parentTask(parentTask)
                .build();
        
        subtaskDTO = SubtaskDTO.builder().id(1000L).title("New Subtask").build();
    }

    @Test
    @DisplayName("createSubtask should save and return SubtaskDTO when parent task exists")
    void createSubtask_whenParentTaskExists_shouldSaveAndReturnSubtaskDTO() {
        // Arrange
        when(taskRepository.findById(parentTask.getId())).thenReturn(Optional.of(parentTask));
        when(subtaskRepository.save(any(Subtask.class))).thenReturn(subtask);
        when(mapperUtil.toSubtaskDTO(subtask)).thenReturn(subtaskDTO);

        // Act
        SubtaskDTO result = subtaskService.createSubtask(parentTask.getId(), createSubtaskRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo(createSubtaskRequest.getTitle());
        verify(subtaskRepository, times(1)).save(any(Subtask.class));
    }

    @Test
    @DisplayName("createSubtask should throw ResourceNotFoundException when parent task does not exist")
    void createSubtask_whenParentTaskDoesNotExist_shouldThrowResourceNotFoundException() {
        // Arrange
        when(taskRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> subtaskService.createSubtask(99L, createSubtaskRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Task not found with id : '99'");
    }

    @Test
    @DisplayName("isProjectOwnerOfSubtask should return true for the project owner")
    void isProjectOwnerOfSubtask_whenUserIsOwner_shouldReturnTrue() {
        // Arrange
        when(subtaskRepository.findById(subtask.getId())).thenReturn(Optional.of(subtask));

        // Act
        boolean result = subtaskService.isProjectOwnerOfSubtask(subtask.getId(), projectOwner.getEmail());

        // Assert
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("isProjectOwnerOfSubtask should return false for a different user")
    void isProjectOwnerOfSubtask_whenUserIsNotOwner_shouldReturnFalse() {
        // Arrange
        when(subtaskRepository.findById(subtask.getId())).thenReturn(Optional.of(subtask));

        // Act
        boolean result = subtaskService.isProjectOwnerOfSubtask(subtask.getId(), "another.user@example.com");

        // Assert
        assertThat(result).isFalse();
    }
}