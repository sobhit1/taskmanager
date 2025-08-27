package com.example.taskmanager.controller;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.ProjectDTO;
import com.example.taskmanager.dto.TaskDTO;
import com.example.taskmanager.dto.UpdateProjectRequest;
import com.example.taskmanager.service.ProjectService;
import com.example.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing projects.
 * Endpoints are secured to ensure that only project owners or administrators can perform
 * sensitive operations like updating or deleting projects.
 */
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
@Tag(name = "Project Management", description = "Endpoints for creating, reading, updating, and deleting projects")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;

    /**
     * Creates a new project. The currently authenticated user will become the project owner.
     *
     * @param request The request body containing the project's details.
     * @param authentication The authentication object for the current user.
     * @return A ResponseEntity containing the created ProjectDTO with an HTTP status of 201 (Created).
     */
    @Operation(summary = "Create a new project", description = "Any authenticated user can create a new project.")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ProjectDTO> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            Authentication authentication
    ) {
        ProjectDTO createdProject = projectService.createProject(request, authentication.getName());
        // UPDATED LINE: Use .status().body() for the correct 201 Created response.
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
    }

    /**
     * Retrieves a paginated list of projects for the currently authenticated user.
     *
     * @param authentication The authentication object for the current user.
     * @param pageable Pagination information.
     * @return A ResponseEntity containing a page of the user's projects.
     */
    @Operation(summary = "Get projects for current user", description = "Retrieves a paginated list of projects owned by or assigned to the current user.")
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<ProjectDTO>> getProjectsForCurrentUser(Authentication authentication, Pageable pageable) {
        Page<ProjectDTO> projects = projectService.getProjectsForUser(authentication.getName(), pageable);
        return ResponseEntity.ok(projects);
    }

    /**
     * Retrieves a single project by its ID.
     * Access is restricted to administrators or the owner of the project.
     *
     * @param projectId The ID of the project to retrieve.
     * @return A ResponseEntity containing the requested ProjectDTO.
     */
    @Operation(
            summary = "Get project by ID",
            description = "Retrieves a single project. Requires ADMIN role or project ownership.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Project found"),
                    @ApiResponse(responseCode = "403", description = "Forbidden - User is not the owner"),
                    @ApiResponse(responseCode = "404", description = "Project not found")
            }
    )
    @GetMapping("/{projectId}")
    @PreAuthorize("hasRole('ADMIN') or @projectService.isOwner(#projectId, principal.username)")
    public ResponseEntity<ProjectDTO> getProjectById(
            @Parameter(description = "ID of the project to retrieve") @PathVariable Long projectId
    ) {
        ProjectDTO project = projectService.getProjectById(projectId);
        return ResponseEntity.ok(project);
    }

    /**
     * Updates an existing project.
     * Access is restricted to administrators or the owner of the project.
     *
     * @param projectId The ID of the project to update.
     * @param request The request body with the updated details.
     * @return A ResponseEntity containing the updated ProjectDTO.
     */
    @Operation(
            summary = "Update a project",
            description = "Updates an existing project. Requires ADMIN role or project ownership."
    )
    @PutMapping("/{projectId}")
    @PreAuthorize("hasRole('ADMIN') or @projectService.isOwner(#projectId, principal.username)")
    public ResponseEntity<ProjectDTO> updateProject(
            @Parameter(description = "ID of the project to update") @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request
    ) {
        ProjectDTO updatedProject = projectService.updateProject(projectId, request);
        return ResponseEntity.ok(updatedProject);
    }

    /**
     * Deletes a project.
     * Access is restricted to administrators or the owner of the project.
     *
     * @param projectId The ID of the project to delete.
     * @return A ResponseEntity with no content and an HTTP status of 204.
     */
    @Operation(
            summary = "Delete a project",
            description = "Deletes an existing project. Requires ADMIN role or project ownership."
    )
    @DeleteMapping("/{projectId}")
    @PreAuthorize("hasRole('ADMIN') or @projectService.isOwner(#projectId, principal.username)")
    public ResponseEntity<Void> deleteProject(
            @Parameter(description = "ID of the project to delete") @PathVariable Long projectId
    ) {
        projectService.deleteProject(projectId);
        // UPDATED LINE: This was already correct but is confirmed here.
        return ResponseEntity.noContent().build();
    }

    /**
     * Retrieves all tasks associated with a specific project.
     * Access is restricted to administrators or the owner of the project.
     *
     * @param projectId The ID of the project.
     * @param pageable Pagination information.
     * @return A ResponseEntity containing a page of the project's tasks.
     */
    @Operation(
            summary = "Get tasks for a project",
            description = "Retrieves all tasks within a specific project. Requires ADMIN role or project ownership."
    )
    @GetMapping("/{projectId}/tasks")
    @PreAuthorize("hasRole('ADMIN') or @projectService.isOwner(#projectId, principal.username)")
    public ResponseEntity<Page<TaskDTO>> getTasksByProject(
            @Parameter(description = "ID of the project") @PathVariable Long projectId,
            Pageable pageable
    ) {
        Page<TaskDTO> tasks = taskService.getTasksByProjectId(projectId, pageable);
        return ResponseEntity.ok(tasks);
    }
}