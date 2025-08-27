package com.example.taskmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for representing User data in API responses.
 * This object is a safe representation of a User, excluding sensitive
 * information such as the password.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    /**
     * The unique identifier for the user.
     */
    private Long id;

    /**
     * The user's first name.
     */
    private String firstName;

    /**
     * The user's last name.
     */
    private String lastName;

    /**
     * The user's email address, which is also used for login.
     */
    private String email;

    /**
     * The role assigned to the user (e.g., "ROLE_ADMIN", "ROLE_USER").
     */
    private String role;
}