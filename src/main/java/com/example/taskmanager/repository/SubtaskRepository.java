package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Subtask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the {@link Subtask} entity.
 */
@Repository
public interface SubtaskRepository extends JpaRepository<Subtask, Long> {

    /**
     * Finds all subtasks associated with a specific parent task.
     *
     * @param parentTaskId The ID of the parent task.
     * @return A {@link List} of subtasks for the specified parent task.
     */
    List<Subtask> findByParentTaskId(Long parentTaskId);
}