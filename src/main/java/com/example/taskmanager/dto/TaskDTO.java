package com.example.taskmanager.dto;

import com.example.taskmanager.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for representing Task data in API responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {

    /**
     * The unique identifier for the task.
     */
    private Long id;

    /**
     * The title of the task.
     */
    private String title;

    /**
     * A detailed description of the task.
     */
    private String description;

    /**
     * The current status of the task (e.g., TO_DO, IN_PROGRESS, DONE).
     */
    private TaskStatus status;

    /**
     * The due date for the task.
     */
    private LocalDate dueDate;

    /**
     * The ID of the project this task belongs to.
     */
    private Long projectId;

    /**
     * The user assigned to this task.
     * This can be null if the task is unassigned.
     */
    private UserDTO assignee;

    /**
     * The timestamp when the task was created.
     */
    private LocalDateTime createdAt;

    /**
     * The timestamp when the task was last updated.
     */
    private LocalDateTime updatedAt;
}