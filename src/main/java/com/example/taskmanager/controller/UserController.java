package com.example.taskmanager.controller;

import com.example.taskmanager.dto.UpdateUserRequest;
import com.example.taskmanager.dto.UserDTO;
import com.example.taskmanager.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing users.
 * Provides endpoints for CRUD operations on user accounts, with role-based access control.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints for managing user profiles")
@SecurityRequirement(name = "bearerAuth") // Indicates that endpoints here require JWT authentication
public class UserController {

    private final UserService userService;

    /**
     * Retrieves a paginated list of all users.
     * This endpoint is restricted to users with the 'ADMIN' role.
     *
     * @param pageable Pagination information (page, size, sort).
     * @return A ResponseEntity containing a Page of UserDTOs.
     */
    @Operation(
            summary = "Get all users (Admin only)",
            description = "Retrieves a paginated list of all users. Requires ADMIN role.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of users"),
                    @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions")
            }
    )
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<UserDTO>> getAllUsers(Pageable pageable) {
        Page<UserDTO> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    /**
     * Retrieves the profile of the currently authenticated user.
     *
     * @param authentication The Authentication object provided by Spring Security.
     * @return A ResponseEntity containing the UserDTO of the current user.
     */
    @Operation(
            summary = "Get current user's profile",
            description = "Retrieves the profile information for the currently logged-in user."
    )
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDTO> getCurrentUserProfile(Authentication authentication) {
        // The principal's name is the user's email, as set in our UserDetailsService implementation.
        String userEmail = authentication.getName();
        UserDTO userDTO = userService.findUserByEmail(userEmail);
        return ResponseEntity.ok(userDTO);
    }

    /**
     * Retrieves a specific user by their ID.
     * This endpoint is restricted to users with the 'ADMIN' role.
     *
     * @param id The ID of the user to retrieve.
     * @return A ResponseEntity containing the UserDTO.
     */
    @Operation(
            summary = "Get user by ID (Admin only)",
            description = "Retrieves a single user by their unique ID. Requires ADMIN role.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User found"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO> getUserById(
            @Parameter(description = "ID of the user to be retrieved") @PathVariable Long id) {
        UserDTO userDTO = userService.getUserById(id);
        return ResponseEntity.ok(userDTO);
    }

    /**
     * Updates the profile of a specific user.
     * This endpoint is restricted to users with the 'ADMIN' role.
     *
     * @param id      The ID of the user to update.
     * @param request The request body containing the updated user details.
     * @return A ResponseEntity containing the updated UserDTO.
     */
    @Operation(
            summary = "Update a user's profile (Admin only)",
            description = "Updates the details of an existing user by their ID. Requires ADMIN role.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User updated successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid input"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO> updateUser(
            @Parameter(description = "ID of the user to be updated") @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        UserDTO updatedUser = userService.updateUser(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Deletes a user by their ID.
     * This endpoint is restricted to users with the 'ADMIN' role.
     *
     * @param id The ID of the user to delete.
     * @return A ResponseEntity with no content.
     */
    @Operation(
            summary = "Delete a user (Admin only)",
            description = "Permanently deletes a user by their ID. Requires ADMIN role.",
            responses = {
                    @ApiResponse(responseCode = "240", description = "User deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID of the user to be deleted") @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}