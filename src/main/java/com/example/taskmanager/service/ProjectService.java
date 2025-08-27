package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.ProjectDTO;
import com.example.taskmanager.dto.UpdateProjectRequest;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for handling business logic related to Projects.
 */
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final MapperUtil mapperUtil;

    /**
     * Creates a new project for a given user.
     *
     * @param request The DTO containing the details for the new project.
     * @param userEmail The email of the user who will own the project.
     * @return The DTO of the newly created project.
     */
    @Transactional
    public ProjectDTO createProject(CreateProjectRequest request, String userEmail) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .build();

        Project savedProject = projectRepository.save(project);
        return mapperUtil.toProjectDTO(savedProject);
    }

    /**
     * Retrieves a paginated list of projects for a specific user.
     *
     * @param userEmail The email of the user whose projects are to be retrieved.
     * @param pageable Pagination information.
     * @return A Page of ProjectDTOs.
     */
    @Transactional(readOnly = true)
    public Page<ProjectDTO> getProjectsForUser(String userEmail, Pageable pageable) {
        User owner = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        Page<Project> projects = projectRepository.findByOwner(owner, pageable);
        return projects.map(mapperUtil::toProjectDTO);
    }

    /**
     * Retrieves a single project by its ID.
     *
     * @param projectId The ID of the project.
     * @return The ProjectDTO of the found project.
     */
    @Transactional(readOnly = true)
    public ProjectDTO getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
        return mapperUtil.toProjectDTO(project);
    }

    /**
     * Updates an existing project's details.
     *
     * @param projectId The ID of the project to update.
     * @param request The DTO containing the updated details.
     * @return The DTO of the updated project.
     */
    @Transactional
    public ProjectDTO updateProject(Long projectId, UpdateProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        project.setName(request.getName());
        project.setDescription(request.getDescription());

        Project updatedProject = projectRepository.save(project);
        return mapperUtil.toProjectDTO(updatedProject);
    }

    /**
     * Deletes a project by its ID.
     *
     * @param projectId The ID of the project to delete.
     */
    @Transactional
    public void deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project", "id", projectId);
        }
        projectRepository.deleteById(projectId);
    }

    /**
     * Checks if a user is the owner of a specific project.
     * This method is used by Spring Security's @PreAuthorize annotation.
     *
     * @param projectId The ID of the project.
     * @param userEmail The email of the user to check.
     * @return true if the user is the owner, false otherwise.
     */
    @Transactional(readOnly = true)
    public boolean isOwner(Long projectId, String userEmail) {
        return projectRepository.findById(projectId)
                .map(project -> project.getOwner().getEmail().equals(userEmail))
                .orElse(false); // If project not found, ownership check is false.
    }
}