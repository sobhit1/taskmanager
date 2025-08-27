package com.example.taskmanager.service;

import com.example.taskmanager.config.JwtUtil;
import com.example.taskmanager.dto.AuthRequest;
import com.example.taskmanager.dto.AuthResponse;
import com.example.taskmanager.dto.RegisterRequest;
import com.example.taskmanager.dto.UserDTO;
import com.example.taskmanager.entity.Role;
import com.example.taskmanager.entity.RoleName;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.exception.UserAlreadyExistsException;
import com.example.taskmanager.repository.RoleRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.util.MapperUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the AuthService.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    // Mocks for all dependencies of AuthService
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private MapperUtil mapperUtil;

    // Injects the mocks into the service instance
    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private User user;
    private Role userRole;
    private UserDTO userDTO;

    @BeforeEach
    void setUp() {
        // Common setup for test data
        registerRequest = RegisterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("password123")
                .build();
        
        userRole = Role.builder().id(1).name(RoleName.ROLE_USER).build();

        user = User.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("hashedPassword")
                .role(userRole)
                .build();
        
        userDTO = UserDTO.builder().id(1L).email(user.getEmail()).build();
    }

    @Test
    @DisplayName("Register should save a new user and return AuthResponse when email is not taken")
    void register_whenEmailNotExists_thenSavesUserAndReturnsAuthResponse() {
        // Arrange: Configure mock behaviors
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(roleRepository.findByName(RoleName.ROLE_USER)).thenReturn(Optional.of(userRole));
        when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtUtil.generateToken(any(User.class))).thenReturn("accessToken");
        when(jwtUtil.generateRefreshToken(any(User.class))).thenReturn("refreshToken");
        when(mapperUtil.toUserDTO(any(User.class))).thenReturn(userDTO);

        // Act: Call the method under test
        AuthResponse authResponse = authService.register(registerRequest);

        // Assert: Verify the results
        assertThat(authResponse).isNotNull();
        assertThat(authResponse.getAccessToken()).isEqualTo("accessToken");
        assertThat(authResponse.getRefreshToken()).isEqualTo("refreshToken");
        assertThat(authResponse.getUser().getEmail()).isEqualTo(registerRequest.getEmail());

        // Verify that save was called on the repository
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Register should throw UserAlreadyExistsException when email is already taken")
    void register_whenEmailExists_thenThrowsUserAlreadyExistsException() {
        // Arrange: Mock the user repository to find an existing user
        when(userRepository.findByEmail(registerRequest.getEmail())).thenReturn(Optional.of(user));

        // Act & Assert: Check that the correct exception is thrown
        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("User with email " + registerRequest.getEmail() + " already exists.");
        
        // Verify that save was never called
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Login should return AuthResponse on successful authentication")
    void login_whenCredentialsAreValid_thenReturnsAuthResponse() {
        // Arrange
        AuthRequest authRequest = new AuthRequest("john.doe@example.com", "password123");
        when(userRepository.findByEmail(authRequest.getEmail())).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(any(User.class))).thenReturn("newAccessToken");
        when(jwtUtil.generateRefreshToken(any(User.class))).thenReturn("newRefreshToken");
        when(mapperUtil.toUserDTO(any(User.class))).thenReturn(userDTO);

        // Act
        AuthResponse authResponse = authService.login(authRequest);

        // Assert
        assertThat(authResponse).isNotNull();
        assertThat(authResponse.getAccessToken()).isEqualTo("newAccessToken");
        
        // Verify that the authentication manager was called
        verify(authenticationManager, times(1)).authenticate(any());
    }
}