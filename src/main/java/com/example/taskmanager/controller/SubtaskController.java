package com.example.taskmanager.controller;

import com.example.taskmanager.dto.AssignUserRequest;
import com.example.taskmanager.dto.CreateSubtaskRequest;
import com.example.taskmanager.dto.SubtaskDTO;
import com.example.taskmanager.dto.UpdateSubtaskRequest;
import com.example.taskmanager.entity.TaskStatus;
import com.example.taskmanager.service.SubtaskService;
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

import java.util.List;

/**
 * REST controller for managing subtasks.
 * Provides endpoints for subtask CRUD operations, assignment, and status updates,
 * all nested under their parent tasks.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Subtask Management", description = "Endpoints for managing subtasks")
@SecurityRequirement(name = "bearerAuth")
public class SubtaskController {

    private final SubtaskService subtaskService;

    /**
     * Creates a new subtask for a given parent task.
     * Requires the user to be an Admin or the owner of the parent task's project.
     *
     * @param taskId The ID of the parent task.
     * @param request The request body containing the subtask details.
     * @return A ResponseEntity with the created SubtaskDTO.
     */
    @Operation(summary = "Create a subtask", description = "Creates a new subtask under a specific task. Requires project ownership or ADMIN role.")
    @PostMapping("/tasks/{taskId}/subtasks")
    @PreAuthorize("hasRole('ADMIN') or @taskService.isProjectOwnerOfTask(#taskId, principal.username)")
    public ResponseEntity<SubtaskDTO> createSubtask(
            @Parameter(description = "ID of the parent task") @PathVariable Long taskId,
            @Valid @RequestBody CreateSubtaskRequest request) {
        SubtaskDTO createdSubtask = subtaskService.createSubtask(taskId, request);
        // UPDATED LINE: Use .status().body() for the correct 201 Created response.
        return ResponseEntity.status(HttpStatus.CREATED).body(createdSubtask);
    }

    /**
     * Retrieves all subtasks for a specific parent task.
     * Requires the user to have viewing permissions for the parent task.
     *
     * @param taskId The ID of the parent task.
     * @return A list of SubtaskDTOs.
     */
    @Operation(summary = "Get all subtasks for a task", description = "Retrieves all subtasks for a task. Requires view permission on the parent task.")
    @GetMapping("/tasks/{taskId}/subtasks")
    @PreAuthorize("hasRole('ADMIN') or @taskService.canViewTask(#taskId, principal.username)")
    public ResponseEntity<List<SubtaskDTO>> getSubtasksForTask(
            @Parameter(description = "ID of the parent task") @PathVariable Long taskId) {
        List<SubtaskDTO> subtasks = subtaskService.getSubtasksByTaskId(taskId);
        return ResponseEntity.ok(subtasks);
    }

    /**
     * Retrieves a single subtask by its ID.
     * Requires the user to have viewing permissions for the subtask.
     *
     * @param subtaskId The ID of the subtask.
     * @return A ResponseEntity containing the SubtaskDTO.
     */
    @Operation(summary = "Get subtask by ID", description = "Retrieves a single subtask. Requires view permission.")
    @GetMapping("/subtasks/{subtaskId}")
    @PreAuthorize("hasRole('ADMIN') or @subtaskService.canViewSubtask(#subtaskId, principal.username)")
    public ResponseEntity<SubtaskDTO> getSubtaskById(
            @Parameter(description = "ID of the subtask") @PathVariable Long subtaskId) {
        SubtaskDTO subtask = subtaskService.getSubtaskById(subtaskId);
        return ResponseEntity.ok(subtask);
    }

    /**
     * Updates a subtask's details.
     * Requires the user to be an Admin or the project owner of the parent task.
     *
     * @param subtaskId The ID of the subtask to update.
     * @param request The request body with the updated details.
     * @return A ResponseEntity containing the updated SubtaskDTO.
     */
    @Operation(summary = "Update a subtask", description = "Updates a subtask's details. Requires project ownership or ADMIN role.")
    @PutMapping("/subtasks/{subtaskId}")
    @PreAuthorize("hasRole('ADMIN') or @subtaskService.isProjectOwnerOfSubtask(#subtaskId, principal.username)")
    public ResponseEntity<SubtaskDTO> updateSubtask(
            @Parameter(description = "ID of the subtask") @PathVariable Long subtaskId,
            @Valid @RequestBody UpdateSubtaskRequest request) {
        SubtaskDTO updatedSubtask = subtaskService.updateSubtask(subtaskId, request);
        return ResponseEntity.ok(updatedSubtask);
    }

    /**
     * Deletes a subtask.
     * Requires the user to be an Admin or the project owner of the parent task.
     *
     * @param subtaskId The ID of the subtask to delete.
     * @return A ResponseEntity with no content.
     */
    @Operation(summary = "Delete a subtask", description = "Deletes a subtask. Requires project ownership or ADMIN role.")
    @DeleteMapping("/subtasks/{subtaskId}")
    @PreAuthorize("hasRole('ADMIN') or @subtaskService.isProjectOwnerOfSubtask(#subtaskId, principal.username)")
    public ResponseEntity<Void> deleteSubtask(
            @Parameter(description = "ID of the subtask") @PathVariable Long subtaskId) {
        subtaskService.deleteSubtask(subtaskId);
        // This line is already correct.
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Updates the status of a subtask.
     * Requires the user to be an Admin, project owner, or the assignee of the subtask.
     *
     * @param subtaskId The ID of the subtask.
     * @param status The new status.
     * @return A ResponseEntity containing the updated SubtaskDTO.
     */
    @Operation(summary = "Update subtask status", description = "Updates a subtask's status. Requires project ownership, ADMIN role, or subtask assignment.")
    @PatchMapping("/subtasks/{subtaskId}/status")
    @PreAuthorize("hasRole('ADMIN') or @subtaskService.isProjectOwnerOfSubtask(#subtaskId, principal.username) or @subtaskService.isAssignee(#subtaskId, principal.username)")
    public ResponseEntity<SubtaskDTO> updateSubtaskStatus(
        @Parameter(description = "ID of the subtask") @PathVariable Long subtaskId,
        @RequestParam("status") TaskStatus status) {
        SubtaskDTO updatedSubtask = subtaskService.updateSubtaskStatus(subtaskId, status);
        return ResponseEntity.ok(updatedSubtask);
    }

    /**
     * Assigns a user to a subtask.
     * Requires the user to be an Admin or the project owner.
     *
     * @param subtaskId The ID of the subtask.
     * @param request Contains the userId to be assigned.
     * @return A ResponseEntity containing the updated SubtaskDTO.
     */
    @Operation(summary = "Assign user to subtask", description = "Assigns a user to a subtask. Requires project ownership or ADMIN role.")
    @PatchMapping("/subtasks/{subtaskId}/assignee")
    @PreAuthorize("hasRole('ADMIN') or @subtaskService.isProjectOwnerOfSubtask(#subtaskId, principal.username)")
    public ResponseEntity<SubtaskDTO> assignUserToSubtask(
        @Parameter(description = "ID of the subtask") @PathVariable Long subtaskId,
        @Valid @RequestBody AssignUserRequest request) {
        SubtaskDTO updatedSubtask = subtaskService.assignSubtaskToUser(subtaskId, request.getUserId());
        return ResponseEntity.ok(updatedSubtask);
    }
}