-- Crime Reporting System — MySQL schema
-- Run as an administrative MySQL user:  mysql -u root -p < schema.sql
-- Then set a strong password for the application account (see README.md).

CREATE DATABASE IF NOT EXISTS crime_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE crime_system;

CREATE TABLE IF NOT EXISTS users (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    -- PBKDF2-HMAC-SHA256 hash in the form pbkdf2_sha256$iterations$salt$hash (never plaintext)
    password   VARCHAR(255) NOT NULL,
    role       ENUM('Citizen', 'Police') NOT NULL DEFAULT 'Citizen',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Least-privilege application account: it can only read users and add new ones.
-- Replace the placeholder before running, or run ALTER USER afterwards.
CREATE USER IF NOT EXISTS 'crs_app'@'localhost' IDENTIFIED BY 'CHANGE_ME_BEFORE_USE';
GRANT SELECT, INSERT ON crime_system.users TO 'crs_app'@'localhost';

-- Police accounts are never self-registered. Register normally in the app,
-- then a database administrator promotes the account:
--   UPDATE crime_system.users SET role = 'Police' WHERE username = 'officer_username';
