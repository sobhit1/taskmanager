package com.example.taskmanager.util;

import com.example.taskmanager.dto.*;
import com.example.taskmanager.entity.*;
import org.springframework.stereotype.Component;

/**
 * A utility component for mapping between JPA entities and DTOs.
 * This centralizes mapping logic, promoting code reuse and easier maintenance.
 */
@Component
public class MapperUtil {

    /**
     * Converts a User entity to a UserDTO.
     *
     * @param user The User entity.
     * @return The corresponding UserDTO, or null if the input is null.
     */
    public UserDTO toUserDTO(User user) {
        if (user == null) {
            return null;
        }
        return UserDTO.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole().getName().name())
                .build();
    }

    /**
     * Converts a Project entity to a ProjectDTO.
     *
     * @param project The Project entity.
     * @return The corresponding ProjectDTO, or null if the input is null.
     */
    public ProjectDTO toProjectDTO(Project project) {
        if (project == null) {
            return null;
        }
        return ProjectDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .owner(toUserDTO(project.getOwner())) // Recursively map the owner
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    /**
     * Converts a Task entity to a TaskDTO.
     *
     * @param task The Task entity.
     * @return The corresponding TaskDTO, or null if the input is null.
     */
    public TaskDTO toTaskDTO(Task task) {
        if (task == null) {
            return null;
        }
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .projectId(task.getProject().getId())
                .assignee(toUserDTO(task.getAssignee())) // Handles null assignee gracefully
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }

    /**
     * Converts a Subtask entity to a SubtaskDTO.
     *
     * @param subtask The Subtask entity.
     * @return The corresponding SubtaskDTO, or null if the input is null.
     */
    public SubtaskDTO toSubtaskDTO(Subtask subtask) {
        if (subtask == null) {
            return null;
        }
        return SubtaskDTO.builder()
                .id(subtask.getId())
                .title(subtask.getTitle())
                .status(subtask.getStatus())
                .parentTaskId(subtask.getParentTask().getId())
                .assignee(toUserDTO(subtask.getAssignee())) // Handles null assignee
                .createdAt(subtask.getCreatedAt())
                .updatedAt(subtask.getUpdatedAt())
                .build();
    }
}