package com.example.taskmanager.repository;

import com.example.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for the {@link User} entity.
 * This interface provides the mechanism for storage, retrieval, and search behavior for User objects.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their email address.
     * This method is essential for the Spring Security authentication process, where
     * the user is looked up by their username (which is their email in this application).
     *
     * @param email The email address of the user to find.
     * @return An {@link Optional} containing the found user, or an empty Optional if no user
     * with the given email exists.
     */
    Optional<User> findByEmail(String email);

}