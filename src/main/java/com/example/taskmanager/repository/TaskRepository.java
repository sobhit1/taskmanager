package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the {@link Task} entity.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Finds all tasks belonging to a specific project, with pagination.
     * Spring Data JPA creates this query by looking for the 'project' field
     * within the Task entity and then the 'id' field within the nested Project entity.
     *
     * @param projectId The ID of the project.
     * @param pageable  Pagination information.
     * @return A {@link Page} of tasks for the specified project.
     */
    Page<Task> findByProjectId(Long projectId, Pageable pageable);

    /**
     * Finds all tasks assigned to a specific user, with pagination.
     *
     * @param assignee The user entity to whom tasks are assigned.
     * @param pageable Pagination information.
     * @return A {@link Page} of tasks assigned to the specified user.
     */
    Page<Task> findByAssignee(User assignee, Pageable pageable);
}