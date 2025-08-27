package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Role;
import com.example.taskmanager.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for the {@link Role} entity.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    /**
     * Finds a role by its name.
     * This is used to retrieve a specific role from the database, for example,
     * to assign the default 'ROLE_USER' to a new user upon registration.
     *
     * @param name The enum name of the role to find.
     * @return An {@link Optional} containing the found role, or an empty Optional if it doesn't exist.
     */
    Optional<Role> findByName(RoleName name);
}