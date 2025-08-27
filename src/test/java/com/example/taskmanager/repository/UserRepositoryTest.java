package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Role;
import com.example.taskmanager.entity.RoleName;
import com.example.taskmanager.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the UserRepository using @DataJpaTest.
 */
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private Role userRole;

    @BeforeEach
    void setUp() {
        // A role must exist to create a user, so we persist one first.
        userRole = Role.builder().name(RoleName.ROLE_USER).build();
        entityManager.persist(userRole);
    }

    @Test
    @DisplayName("When findByEmail is called with an existing email, it should return the user")
    void givenUserExists_whenFindByEmail_thenReturnsUser() {
        // Arrange
        User user = User.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("password123")
                .role(userRole)
                .build();
        entityManager.persist(user);
        entityManager.flush(); // Ensure the user is saved to the test DB

        // Act
        Optional<User> foundUserOptional = userRepository.findByEmail("john.doe@example.com");

        // Assert
        assertThat(foundUserOptional).isPresent();
        assertThat(foundUserOptional.get().getEmail()).isEqualTo(user.getEmail());
        assertThat(foundUserOptional.get().getFirstName()).isEqualTo(user.getFirstName());
    }

    @Test
    @DisplayName("When findByEmail is called with a non-existing email, it should return an empty Optional")
    void givenUserDoesNotExist_whenFindByEmail_thenReturnsEmpty() {
        // Arrange (No user is persisted for this email)

        // Act
        Optional<User> foundUserOptional = userRepository.findByEmail("nonexistent@example.com");

        // Assert
        assertThat(foundUserOptional).isNotPresent();
    }
}