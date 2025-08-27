package com.example.taskmanager.controller;

import com.example.taskmanager.dto.*;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for managing tasks.
 * Provides endpoints for task CRUD operations, assignment, and status updates.
 * Access control is fine-grained, allowing different actions for admins, project owners, and assignees.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Task Management", description = "Endpoints for managing tasks within projects")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;

    /**
     * Creates a new task within a specific project.
     * Only Admins or the owner of the project can create tasks.
     *
     * @param projectId The ID of the project where the task will be created.
     * @param request The request body containing task details.
     * @return A ResponseEntity containing the created TaskDTO.
     */
    @Operation(summary = "Create a new task", description = "Creates a new task within a project. Requires ADMIN role or project ownership.")
    @PostMapping("/projects/{projectId}/tasks")
    @PreAuthorize("hasRole('ADMIN') or @projectService.isOwner(#projectId, principal.username)")
    public ResponseEntity<TaskDTO> createTask(
            @Parameter(description = "ID of the project") @PathVariable Long projectId,
            @Valid @RequestBody CreateTaskRequest request) {
        TaskDTO createdTask = taskService.createTask(projectId, request);
        // UPDATED LINE: Use .status().body() for the correct 201 Created response.
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    /**
     * Retrieves a single task by its ID.
     * Admins, project owners, and the task assignee are allowed to view the task.
     *
     * @param taskId The ID of the task to retrieve.
     * @return A ResponseEntity containing the TaskDTO.
     */
    @Operation(summary = "Get task by ID", description = "Retrieves a task. Requires ADMIN role, project ownership, or task assignment.")
    @GetMapping("/tasks/{taskId}")
    @PreAuthorize("hasRole('ADMIN') or @taskService.canViewTask(#taskId, principal.username)")
    public ResponseEntity<TaskDTO> getTaskById(
            @Parameter(description = "ID of the task") @PathVariable Long taskId) {
        TaskDTO task = taskService.getTaskById(taskId);
        return ResponseEntity.ok(task);
    }

    /**
     * Updates the core details of a task (title, description, due date).
     * Only Admins or the project owner can update a task.
     *
     * @param taskId The ID of the task to update.
     * @param request The request body with updated task details.
     * @return A ResponseEntity containing the updated TaskDTO.
     */
    @Operation(summary = "Update a task's details", description = "Updates a task. Requires ADMIN role or project ownership.")
    @PutMapping("/tasks/{taskId}")
    @PreAuthorize("hasRole('ADMIN') or @taskService.isProjectOwnerOfTask(#taskId, principal.username)")
    public ResponseEntity<TaskDTO> updateTask(
            @Parameter(description = "ID of the task") @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskRequest request) {
        TaskDTO updatedTask = taskService.updateTask(taskId, request);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * Deletes a task.
     * Only Admins or the project owner can delete a task.
     *
     * @param taskId The ID of the task to delete.
     * @return A ResponseEntity with no content.
     */
    @Operation(summary = "Delete a task", description = "Deletes a task. Requires ADMIN role or project ownership.")
    @DeleteMapping("/tasks/{taskId}")
    @PreAuthorize("hasRole('ADMIN') or @taskService.isProjectOwnerOfTask(#taskId, principal.username)")
    public ResponseEntity<Void> deleteTask(
            @Parameter(description = "ID of the task") @PathVariable Long taskId) {
        taskService.deleteTask(taskId);
        // This line is already correct.
        return ResponseEntity.noContent().build();
    }

    /**
     * Updates the status of a task.
     * Admins, project owners, and the task assignee can change the status.
     *
     * @param taskId The ID of the task.
     * @param status The new status for the task.
     * @return A ResponseEntity containing the updated TaskDTO.
     */
    @Operation(summary = "Update task status", description = "Updates a task's status. Requires ADMIN role, project ownership, or task assignment.")
    @PatchMapping("/tasks/{taskId}/status")
    @PreAuthorize("hasRole('ADMIN') or @taskService.isProjectOwnerOfTask(#taskId, principal.username) or @taskService.isAssignee(#taskId, principal.username)")
    public ResponseEntity<TaskDTO> updateTaskStatus(
            @Parameter(description = "ID of the task") @PathVariable Long taskId,
            @RequestParam("status") TaskStatus status) {
        TaskDTO updatedTask = taskService.updateTaskStatus(taskId, status);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * Assigns a user to a task.
     * Only Admins or the project owner can assign users.
     *
     * @param taskId The ID of the task.
     * @param request The request body containing the ID of the user to assign.
     * @return A ResponseEntity containing the updated TaskDTO.
     */
    @Operation(summary = "Assign a user to a task", description = "Assigns a user to a task. Requires ADMIN role or project ownership.")
    @PatchMapping("/tasks/{taskId}/assignee")
    @PreAuthorize("hasRole('ADMIN') or @taskService.isProjectOwnerOfTask(#taskId, principal.username)")
    public ResponseEntity<TaskDTO> assignTaskToUser(
            @Parameter(description = "ID of the task") @PathVariable Long taskId,
            @Valid @RequestBody AssignUserRequest request) {
        TaskDTO updatedTask = taskService.assignTaskToUser(taskId, request.getUserId());
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * Unassigns the user from a task.
     * Only Admins or the project owner can unassign users.
     *
     * @param taskId The ID of the task.
     * @return A ResponseEntity containing the updated TaskDTO.
     */
    @Operation(summary = "Unassign user from a task", description = "Removes user assignment from a task. Requires ADMIN role or project ownership.")
    @DeleteMapping("/tasks/{taskId}/assignee")
    @PreAuthorize("hasRole('ADMIN') or @taskService.isProjectOwnerOfTask(#taskId, principal.username)")
    public ResponseEntity<TaskDTO> unassignTask(
            @Parameter(description = "ID of the task") @PathVariable Long taskId) {
        TaskDTO updatedTask = taskService.unassignTask(taskId);
        return ResponseEntity.ok(updatedTask);
    }
}