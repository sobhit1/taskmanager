package com.example.taskmanager.dto;

import com.example.taskmanager.entity.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for representing Subtask data in API responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubtaskDTO {

    /**
     * The unique identifier for the subtask.
     */
    private Long id;

    /**
     * The title or name of the subtask.
     */
    private String title;

    /**
     * The current status of the subtask (e.g., TO_DO, IN_PROGRESS, DONE).
     */
    private TaskStatus status;

    /**
     * The ID of the parent task this subtask belongs to.
     */
    private Long parentTaskId;

    /**
     * The user assigned to this subtask.
     * This can be null if the subtask is unassigned.
     */
    private UserDTO assignee;

    /**
     * The timestamp when the subtask was created.
     */
    private LocalDateTime createdAt;

    /**
     * The timestamp when the subtask was last updated.
     */
    private LocalDateTime updatedAt;
}