package com.example.taskmanager.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for requests to assign a user to a task or subtask.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignUserRequest {

    /**
     * The unique identifier of the user to be assigned.
     */
    @NotNull(message = "User ID cannot be null")
    private Long userId;
}