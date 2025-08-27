package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the {@link Project} entity.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Finds all projects owned by a specific user, with pagination support.
     * Spring Data JPA automatically creates the query based on the method name.
     * The query will be equivalent to "FROM Project p WHERE p.owner = :owner".
     *
     * @param owner The user entity representing the project owner.
     * @param pageable Pagination information (page number, page size, sorting).
     * @return A {@link Page} of projects owned by the specified user.
     */
    Page<Project> findByOwner(User owner, Pageable pageable);
}