package com.example.taskmanager.service;

import com.example.taskmanager.config.JwtUtil;
import com.example.taskmanager.dto.AuthRequest;
import com.example.taskmanager.dto.AuthResponse;
import com.example.taskmanager.dto.RegisterRequest;
import com.example.taskmanager.dto.UserDTO;
import com.example.taskmanager.entity.Role;
import com.example.taskmanager.entity.RoleName;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.exception.UserAlreadyExistsException;
import com.example.taskmanager.repository.RoleRepository;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for handling authentication logic like registration, login, and token refreshing.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final MapperUtil mapperUtil;

    /**
     * Registers a new user in the system.
     *
     * @param request The registration request containing user details.
     * @return An AuthResponse containing JWT tokens and user information.
     * @throws UserAlreadyExistsException if a user with the same email already exists.
     * @throws ResourceNotFoundException if the default user role is not found.
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 1. Check if user with the email already exists
        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists.");
        });

        // 2. Find the default role for new users
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", RoleName.ROLE_USER.name()));

        // 3. Create and save the new user
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(userRole)
                .build();

        User savedUser = userRepository.save(user);

        // 4. Generate tokens and create the response
        String accessToken = jwtUtil.generateToken(savedUser);
        String refreshToken = jwtUtil.generateRefreshToken(savedUser);
        UserDTO userDto = mapperUtil.toUserDTO(savedUser);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userDto)
                .build();
    }

    /**
     * Authenticates a user and provides them with JWT tokens.
     *
     * @param request The login request containing credentials.
     * @return An AuthResponse containing new JWT tokens and user information.
     */
    public AuthResponse login(AuthRequest request) {
        // 1. Authenticate the user. If credentials are bad, this will throw an exception.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // 2. If authentication is successful, fetch user details
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        // 3. Generate new tokens
        String accessToken = jwtUtil.generateToken(user);
        String refreshToken = jwtUtil.generateRefreshToken(user);
        UserDTO userDto = mapperUtil.toUserDTO(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .user(userDto)
                .build();
    }
    
    /**
     * Refreshes an access token using a valid refresh token.
     *
     * @param refreshToken The refresh token.
     * @return An AuthResponse containing a new access token.
     */
    public AuthResponse refreshToken(String refreshToken) {
        final String userEmail = jwtUtil.extractUsername(refreshToken);
        if (userEmail != null) {
            User user = this.userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

            if (jwtUtil.isTokenValid(refreshToken, user)) {
                String accessToken = jwtUtil.generateToken(user);
                UserDTO userDto = mapperUtil.toUserDTO(user);
                
                return AuthResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken) // Return the same refresh token
                        .user(userDto)
                        .build();
            }
        }
        // If the token is invalid or username is null, an exception will be thrown
        // by the JWT util or the findByEmail check, which is handled globally.
        // A more explicit exception could be thrown here as well.
        throw new SecurityException("Invalid refresh token");
    }
}