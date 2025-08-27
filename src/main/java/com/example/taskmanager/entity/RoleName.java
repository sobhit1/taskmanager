package com.example.taskmanager.entity;

/**
 * Defines the possible user roles in the system.
 * The 'ROLE_' prefix is a convention used by Spring Security.
 */
public enum RoleName {
    ROLE_USER,
    ROLE_PROJECT_OWNER,
    ROLE_ADMIN
}