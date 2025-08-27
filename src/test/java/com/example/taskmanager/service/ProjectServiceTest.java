package com.example.taskmanager.service;

import com.example.taskmanager.dto.CreateProjectRequest;
import com.example.taskmanager.dto.ProjectDTO;
import com.example.taskmanager.entity.Project;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.util.MapperUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the ProjectService.
 */
@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MapperUtil mapperUtil;

    @InjectMocks
    private ProjectService projectService;

    private User user;
    private Project project;
    private ProjectDTO projectDTO;
    private CreateProjectRequest createProjectRequest;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("owner@example.com")
                .firstName("Project")
                .lastName("Owner")
                .build();

        createProjectRequest = CreateProjectRequest.builder()
                .name("New Test Project")
                .description("A description for the test project.")
                .build();

        project = Project.builder()
                .id(10L)
                .name(createProjectRequest.getName())
                .description(createProjectRequest.getDescription())
                .owner(user)
                .build();

        projectDTO = ProjectDTO.builder()
                .id(10L)
                .name(project.getName())
                .build();
    }

    @Test
    @DisplayName("createProject should save a new project when user exists")
    void createProject_whenUserExists_shouldSaveAndReturnProjectDTO() {
        // Arrange
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(mapperUtil.toProjectDTO(project)).thenReturn(projectDTO);

        // Act
        ProjectDTO result = projectService.createProject(createProjectRequest, user.getEmail());

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo(createProjectRequest.getName());
        verify(projectRepository, times(1)).save(any(Project.class));
    }

    @Test
    @DisplayName("createProject should throw ResourceNotFoundException when user does not exist")
    void createProject_whenUserDoesNotExist_shouldThrowResourceNotFoundException() {
        // Arrange
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> projectService.createProject(createProjectRequest, "nouser@example.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found with email : 'nouser@example.com'");
    }

    @Test
    @DisplayName("getProjectById should return ProjectDTO when project is found")
    void getProjectById_whenProjectExists_shouldReturnProjectDTO() {
        // Arrange
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(mapperUtil.toProjectDTO(project)).thenReturn(projectDTO);

        // Act
        ProjectDTO result = projectService.getProjectById(project.getId());

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(project.getId());
    }
    
    @Test
    @DisplayName("isOwner should return true when user email matches project owner email")
    void isOwner_whenUserIsOwner_shouldReturnTrue() {
        // Arrange
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        
        // Act
        boolean result = projectService.isOwner(project.getId(), user.getEmail());
        
        // Assert
        assertThat(result).isTrue();
    }
    
    @Test
    @DisplayName("isOwner should return false when user email does not match")
    void isOwner_whenUserIsNotOwner_shouldReturnFalse() {
        // Arrange
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        
        // Act
        boolean result = projectService.isOwner(project.getId(), "another.user@example.com");
        
        // Assert
        assertThat(result).isFalse();
    }
    
    @Test
    @DisplayName("isOwner should return false when project is not found")
    void isOwner_whenProjectNotFound_shouldReturnFalse() {
        // Arrange
        when(projectRepository.findById(anyLong())).thenReturn(Optional.empty());
        
        // Act
        boolean result = projectService.isOwner(99L, user.getEmail());
        
        // Assert
        assertThat(result).isFalse();
    }
}