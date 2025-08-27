package com.example.taskmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for representing Project data in API responses.
 * It provides a structured view of a project's details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDTO {

    /**
     * The unique identifier for the project.
     */
    private Long id;

    /**
     * The name of the project.
     */
    private String name;

    /**
     * A brief description of the project.
     */
    private String description;

    /**
     * The user who owns the project.
     * Represented by a UserDTO to avoid exposing sensitive user data.
     */
    private UserDTO owner;

    /**
     * The timestamp when the project was created.
     */
    private LocalDateTime createdAt;

    /**
     * The timestamp when the project was last updated.
     */
    private LocalDateTime updatedAt;
}