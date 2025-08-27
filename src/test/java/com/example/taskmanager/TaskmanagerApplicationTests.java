package com.example.taskmanager;

import com.example.taskmanager.entity.User;
import com.example.taskmanager.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Main application context integration test.
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql("/data.sql")
class TaskmanagerApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Application context should load successfully")
    void contextLoads() {
        // This test will pass if the application context starts up without errors.
    }
    
    @Test
    @DisplayName("Default admin user should be created on startup")
    void shouldLoadDefaultAdminUser() {
        // Arrange & Act
        User adminUser = userRepository.findByEmail("admin@example.com").orElse(null);

        // Assert
        assertThat(adminUser).isNotNull();
        assertThat(adminUser.getFirstName()).isEqualTo("Admin");
        assertThat(adminUser.getRole().getName().name()).isEqualTo("ROLE_ADMIN");
    }
}