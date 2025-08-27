package com.example.taskmanager.service;

import com.example.taskmanager.dto.UpdateUserRequest;
import com.example.taskmanager.dto.UserDTO;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.util.MapperUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for managing users.
 * Implements UserDetailsService to integrate with Spring Security for authentication.
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final MapperUtil mapperUtil;

    /**
     * Loads a user by their username (email in this application).
     * This method is the core of the Spring Security integration.
     *
     * @param email The email of the user to load.
     * @return UserDetails object that Spring Security can use for authentication.
     * @throws UsernameNotFoundException if the user cannot be found.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }

    /**
     * Retrieves a paginated list of all users. (Admin operation)
     *
     * @param pageable Pagination information.
     * @return A Page of UserDTOs.
     */
    @Transactional(readOnly = true)
    public Page<UserDTO> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        return users.map(mapperUtil::toUserDTO);
    }

    /**
     * Finds a user by their unique ID.
     *
     * @param id The ID of the user.
     * @return The UserDTO for the found user.
     * @throws ResourceNotFoundException if no user is found with the given ID.
     */
    @Transactional(readOnly = true)
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapperUtil.toUserDTO(user);
    }

    /**
     * Finds a user by their email address.
     *
     * @param email The email of the user.
     * @return The UserDTO for the found user.
     * @throws ResourceNotFoundException if no user is found with the given email.
     */
    @Transactional(readOnly = true)
    public UserDTO findUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return mapperUtil.toUserDTO(user);
    }

    /**
     * Updates an existing user's information. (Admin operation)
     *
     * @param id      The ID of the user to update.
     * @param request The request DTO containing the new user details.
     * @return The updated UserDTO.
     * @throws ResourceNotFoundException if the user is not found.
     */
    @Transactional
    public UserDTO updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        // Note: Role or email changes would require more complex logic and are omitted here.

        User updatedUser = userRepository.save(user);
        return mapperUtil.toUserDTO(updatedUser);
    }

    /**
     * Deletes a user from the system. (Admin operation)
     *
     * @param id The ID of the user to delete.
     * @throws ResourceNotFoundException if the user to be deleted is not found.
     */
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", "id", id);
        }
        userRepository.deleteById(id);
    }
}