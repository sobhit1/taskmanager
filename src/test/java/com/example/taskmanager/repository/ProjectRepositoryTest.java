package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.Role;
import com.example.taskmanager.entity.RoleName;
import com.example.taskmanager.entity.User;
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
 * Integration tests for the ProjectRepository.
 */
@DataJpaTest
class ProjectRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProjectRepository projectRepository;

    private User owner1;
    private User owner2;

    @BeforeEach
    void setUp() {
        Role userRole = entityManager.persist(Role.builder().name(RoleName.ROLE_USER).build());

        owner1 = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("pw1")
                .role(userRole)
                .build();
        entityManager.persist(owner1);

        owner2 = User.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .password("pw2")
                .role(userRole)
                .build();
        entityManager.persist(owner2);

        // Create projects for owner1
        entityManager.persist(Project.builder().name("Project A").owner(owner1).build());
        entityManager.persist(Project.builder().name("Project B").owner(owner1).build());

        // Create a project for owner2
        entityManager.persist(Project.builder().name("Project C").owner(owner2).build());
        
        entityManager.flush();
    }

    @Test
    @DisplayName("findByOwner should return a paginated list of projects for the specified owner")
    void givenProjectsForMultipleOwners_whenFindByOwner_thenReturnsCorrectProjects() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 5);

        // Act
        Page<Project> resultPage = projectRepository.findByOwner(owner1, pageable);

        // Assert
        assertThat(resultPage).isNotNull();
        assertThat(resultPage.getTotalElements()).isEqualTo(2);
        assertThat(resultPage.getContent()).hasSize(2);
        assertThat(resultPage.getContent())
                .allMatch(project -> project.getOwner().equals(owner1))
                .extracting(Project::getName)
                .containsExactlyInAnyOrder("Project A", "Project B");
    }
    
    @Test
    @DisplayName("findByOwner should return an empty page when owner has no projects")
    void givenOwnerWithNoProjects_whenFindByOwner_thenReturnsEmptyPage() {
        // Arrange
        User owner3 = User.builder()
                .firstName("No")
                .lastName("Projects")
                .email("no.projects@example.com")
                .password("pw3")
                .role(entityManager.find(Role.class, 1))
                .build();
        entityManager.persistAndFlush(owner3);
        
        Pageable pageable = PageRequest.of(0, 5);

        // Act
        Page<Project> resultPage = projectRepository.findByOwner(owner3, pageable);

        // Assert
        assertThat(resultPage).isNotNull();
        assertThat(resultPage.getTotalElements()).isZero();
        assertThat(resultPage.getContent()).isEmpty();
    }
}