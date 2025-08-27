-- This script seeds the database with initial data.
-- It's particularly useful for development and for setting up a new production environment
-- with essential records like roles and a default admin user.

-- The "ON CONFLICT (name) DO NOTHING" clause makes this script idempotent,
-- meaning it can be run multiple times without causing errors. If a role with the
-- same name already exists, the INSERT statement is simply ignored.

-- ===================================================================
-- SEED ROLES TABLE
-- ===================================================================
INSERT INTO roles (name) VALUES ('ROLE_USER') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_PROJECT_OWNER') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_ADMIN') ON CONFLICT (name) DO NOTHING;

-- ===================================================================
-- SEED USERS TABLE (DEFAULT ADMIN USER)
-- ===================================================================
-- The password 'AdminPassword123' is pre-hashed using BCrypt.
-- You can generate new hashes in your Java code by using the PasswordEncoder bean.
-- For example: new BCryptPasswordEncoder().encode("your-new-password")
INSERT INTO users (first_name, last_name, email, password, role_id)
SELECT 'Admin',
       'User',
       'admin@example.com',
       '$2a$10$2.H.w.t/23wlzsQp.2nAF.6Zew49L6.gIPwn.A/GvM93QWk4.g88m', -- Hashed 'AdminPassword123'
       (SELECT id FROM roles WHERE name = 'ROLE_ADMIN')
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'admin@example.com'
);