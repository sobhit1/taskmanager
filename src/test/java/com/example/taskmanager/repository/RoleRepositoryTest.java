package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Role;
import com.example.taskmanager.entity.RoleName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the RoleRepository.
 */
@DataJpaTest
class RoleRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    @DisplayName("findByName should return Role when a role with the given name exists")
    void givenRoleExists_whenFindByName_thenReturnsRole() {
        // Arrange
        Role adminRole = Role.builder().name(RoleName.ROLE_ADMIN).build();
        entityManager.persistAndFlush(adminRole);

        // Act
        Optional<Role> foundRoleOptional = roleRepository.findByName(RoleName.ROLE_ADMIN);

        // Assert
        assertThat(foundRoleOptional).isPresent();
        assertThat(foundRoleOptional.get().getName()).isEqualTo(RoleName.ROLE_ADMIN);
    }

    @Test
    @DisplayName("findByName should return empty Optional when role does not exist")
    void givenRoleDoesNotExist_whenFindByName_thenReturnsEmpty() {
        // Arrange (No roles are persisted for this test case)

        // Act
        Optional<Role> foundRoleOptional = roleRepository.findByName(RoleName.ROLE_PROJECT_OWNER);

        // Assert
        assertThat(foundRoleOptional).isNotPresent();
    }
}