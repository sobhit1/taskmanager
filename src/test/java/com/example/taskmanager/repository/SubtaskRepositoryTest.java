package com.example.taskmanager.repository;

import com.example.taskmanager.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the SubtaskRepository.
 */
@DataJpaTest
class SubtaskRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SubtaskRepository subtaskRepository;

    private Task parentTask1;
    private Task parentTask2;

    @BeforeEach
    void setUp() {
        // Setup a full hierarchy: User -> Project -> Task -> Subtask
        Role role = entityManager.persist(Role.builder().name(RoleName.ROLE_USER).build());
        User user = entityManager.persist(User.builder().email("user@test.com").password("pw").firstName("Test").lastName("User").role(role).build());
        Project project = entityManager.persist(Project.builder().name("Test Project").owner(user).build());
        
        parentTask1 = entityManager.persist(Task.builder().title("Parent Task 1").project(project).status(TaskStatus.TO_DO).build());
        parentTask2 = entityManager.persist(Task.builder().title("Parent Task 2").project(project).status(TaskStatus.TO_DO).build());

        // Subtasks for Parent Task 1
        entityManager.persist(Subtask.builder().title("Subtask 1.1").parentTask(parentTask1).status(TaskStatus.TO_DO).build());
        entityManager.persist(Subtask.builder().title("Subtask 1.2").parentTask(parentTask1).status(TaskStatus.TO_DO).build());

        // Subtask for Parent Task 2
        entityManager.persist(Subtask.builder().title("Subtask 2.1").parentTask(parentTask2).status(TaskStatus.TO_DO).build());

        entityManager.flush();
    }

    @Test
    @DisplayName("findByParentTaskId should return all subtasks for the given parent task")
    void givenSubtasksForMultipleTasks_whenFindByParentTaskId_thenReturnsCorrectSubtasks() {
        // Act
        List<Subtask> result = subtaskRepository.findByParentTaskId(parentTask1.getId());

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result)
                .allMatch(subtask -> subtask.getParentTask().getId().equals(parentTask1.getId()))
                .extracting(Subtask::getTitle)
                .containsExactlyInAnyOrder("Subtask 1.1", "Subtask 1.2");
    }

    @Test
    @DisplayName("findByParentTaskId should return an empty list when parent task has no subtasks")
    void givenTaskWithNoSubtasks_whenFindByParentTaskId_thenReturnsEmptyList() {
        // Arrange
        Task taskWithNoSubtasks = entityManager.persist(Task.builder().title("Empty Task").project(entityManager.find(Project.class, 1L)).status(TaskStatus.TO_DO).build());
        entityManager.flush();

        // Act
        List<Subtask> result = subtaskRepository.findByParentTaskId(taskWithNoSubtasks.getId());

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }
}