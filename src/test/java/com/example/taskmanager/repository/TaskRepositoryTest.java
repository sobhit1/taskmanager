package com.example.taskmanager.repository;

import com.example.taskmanager.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the TaskRepository.
 */
@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TaskRepository taskRepository;

    private Project project1;
    private Project project2;
    private User assignee1;
    private User assignee2;

    @BeforeEach
    void setUp() {
        Role role = entityManager.persist(Role.builder().name(RoleName.ROLE_USER).build());
        User owner = entityManager.persist(User.builder().email("owner@test.com").password("pw").firstName("Owner").lastName("User").role(role).build());
        
        assignee1 = entityManager.persist(User.builder().email("assignee1@test.com").password("pw").firstName("Assignee").lastName("One").role(role).build());
        assignee2 = entityManager.persist(User.builder().email("assignee2@test.com").password("pw").firstName("Assignee").lastName("Two").role(role).build());
        
        project1 = entityManager.persist(Project.builder().name("Project 1").owner(owner).build());
        project2 = entityManager.persist(Project.builder().name("Project 2").owner(owner).build());

        // Tasks for Project 1
        entityManager.persist(Task.builder().title("Task A").project(project1).status(TaskStatus.TO_DO).assignee(assignee1).build());
        entityManager.persist(Task.builder().title("Task B").project(project1).status(TaskStatus.TO_DO).assignee(assignee2).build());

        // Task for Project 2
        entityManager.persist(Task.builder().title("Task C").project(project2).status(TaskStatus.TO_DO).assignee(assignee1).build());
        
        // Unassigned Task
        entityManager.persist(Task.builder().title("Task D").project(project1).status(TaskStatus.TO_DO).build());

        entityManager.flush();
    }

    @Test
    @DisplayName("findByProjectId should return a paginated list of tasks for the given project")
    void givenTasksInMultipleProjects_whenFindByProjectId_thenReturnsCorrectTasks() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 5);

        // Act
        Page<Task> resultPage = taskRepository.findByProjectId(project1.getId(), pageable);

        // Assert
        assertThat(resultPage).isNotNull();
        assertThat(resultPage.getTotalElements()).isEqualTo(3);
        assertThat(resultPage.getContent())
                .extracting(Task::getTitle)
                .containsExactlyInAnyOrder("Task A", "Task B", "Task D");
    }

    @Test
    @DisplayName("findByAssignee should return a paginated list of tasks for the given user")
    void givenTasksForMultipleAssignees_whenFindByAssignee_thenReturnsCorrectTasks() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 5);

        // Act
        Page<Task> resultPage = taskRepository.findByAssignee(assignee1, pageable);

        // Assert
        assertThat(resultPage).isNotNull();
        assertThat(resultPage.getTotalElements()).isEqualTo(2);
        assertThat(resultPage.getContent())
                .extracting(Task::getTitle)
                .containsExactlyInAnyOrder("Task A", "Task C");
    }
}