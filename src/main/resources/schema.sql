-- This schema file provides the structure for the PostgreSQL database.
-- It is optional if you use hibernate.ddl-auto=update or create, but is
-- highly recommended for production environments where you want full control over the schema.

-- ===================================================================
-- Enable pgcrypto extension for UUID generation if needed in the future
-- CREATE EXTENSION IF NOT EXISTS "pgcrypto";
-- ===================================================================

-- Drop existing tables in reverse order of dependency to avoid foreign key constraints
DROP TABLE IF EXISTS subtasks;
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS projects;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;

-- ===================================================================
-- ROLES TABLE
-- Stores the different user roles (e.g., ROLE_USER, ROLE_ADMIN).
-- ===================================================================
CREATE TABLE roles (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE
);
COMMENT ON TABLE roles IS 'Stores user roles like ROLE_USER, ROLE_ADMIN, ROLE_PROJECT_OWNER.';


-- ===================================================================
-- USERS TABLE
-- Stores user account information.
-- ===================================================================
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    first_name  VARCHAR(50) NOT NULL,
    last_name   VARCHAR(50) NOT NULL,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role_id     INTEGER NOT NULL,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
        ON DELETE RESTRICT
);
CREATE INDEX idx_users_email ON users(email);
COMMENT ON TABLE users IS 'Stores user credentials and profile information.';


-- ===================================================================
-- PROJECTS TABLE
-- Stores project information, linked to an owner (user).
-- ===================================================================
CREATE TABLE projects (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    description  TEXT,
    owner_id     BIGINT NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_projects_owner
        FOREIGN KEY (owner_id)
        REFERENCES users(id)
        ON DELETE CASCADE -- If a user is deleted, their projects are also deleted.
);
CREATE INDEX idx_projects_owner_id ON projects(owner_id);
COMMENT ON TABLE projects IS 'Stores project details and links them to a user owner.';


-- ===================================================================
-- TASKS TABLE
-- Stores tasks, linked to a project and an optional assignee (user).
-- ===================================================================
CREATE TABLE tasks (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(150) NOT NULL,
    description  TEXT,
    status       VARCHAR(20) NOT NULL DEFAULT 'TO_DO',
    due_date     DATE,
    project_id   BIGINT NOT NULL,
    assignee_id  BIGINT,
    created_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_tasks_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id)
        ON DELETE CASCADE, -- If a project is deleted, its tasks are also deleted.

    CONSTRAINT fk_tasks_assignee
        FOREIGN KEY (assignee_id)
        REFERENCES users(id)
        ON DELETE SET NULL -- If an assigned user is deleted, the task becomes unassigned.
);
CREATE INDEX idx_tasks_project_id ON tasks(project_id);
CREATE INDEX idx_tasks_assignee_id ON tasks(assignee_id);
COMMENT ON TABLE tasks IS 'Stores individual tasks within a project.';


-- ===================================================================
-- SUBTASKS TABLE
-- Stores subtasks, linked to a parent task.
-- ===================================================================
CREATE TABLE subtasks (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(150) NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'TO_DO',
    parent_task_id   BIGINT NOT NULL,
    assignee_id      BIGINT,
    created_at       TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_subtasks_parent_task
        FOREIGN KEY (parent_task_id)
        REFERENCES tasks(id)
        ON DELETE CASCADE, -- If a parent task is deleted, its subtasks are also deleted.

    CONSTRAINT fk_subtasks_assignee
        FOREIGN KEY (assignee_id)
        REFERENCES users(id)
        ON DELETE SET NULL -- If an assigned user is deleted, the subtask becomes unassigned.
);
CREATE INDEX idx_subtasks_parent_task_id ON subtasks(parent_task_id);
COMMENT ON TABLE subtasks IS 'Stores sub-items for a parent task.';