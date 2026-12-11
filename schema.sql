-- =============================================================================
-- CampusCare: Campus Complaint Management System
-- Relational Database Schema Specification (MySQL 8.0+ / MariaDB / PostgreSQL)
-- Academic Year: 2026 | Master of Computer Applications (MCA)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS campuscare_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campuscare_db;

-- -----------------------------------------------------------------------------
-- 1. Table: students
-- Stores registered student credentials and authentication hashes
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    student_id VARCHAR(20) NOT NULL PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_student_id CHECK (student_id REGEXP '^[0-9]{2}MCAB[0-9]{2}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------------------------------
-- 2. Table: complaints
-- Stores campus grievances, categorization, progress lifecycle, and locations
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS complaints (
    complaint_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    location VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    status ENUM('Pending', 'In Progress', 'Resolved') DEFAULT 'Pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------------------------------
-- 3. Default Seed Data (Phase 2 & Phase 4 Reference Demonstrations)
-- -----------------------------------------------------------------------------
-- Default Demo Student: Midhun K (Password: Midhun@123, SHA-256 hash)
INSERT INTO students (student_id, student_name, email, password_hash)
VALUES (
    '26MCAB59',
    'Midhun K',
    'midhun@kjit.ac.in',
    '382b6b6fbcfdddfbc865248fe6d5a15a0c6487e416a40b904ff89680ee111718'
) ON DUPLICATE KEY UPDATE student_name = VALUES(student_name);

-- Default Demo Complaint #101
INSERT INTO complaints (complaint_id, student_id, student_name, category, location, description, status)
VALUES (
    101,
    '26MCAB59',
    'Midhun K',
    'Computer Lab',
    'I MCA B',
    'Class screen is not working properly.',
    'Pending'
) ON DUPLICATE KEY UPDATE status = VALUES(status);

-- -----------------------------------------------------------------------------
-- 4. Useful Administrative Queries
-- -----------------------------------------------------------------------------
-- Total complaints breakdown by status:
-- SELECT status, COUNT(*) AS count FROM complaints GROUP BY status;

-- Search complaint by ID:
-- SELECT * FROM complaints WHERE complaint_id = 101;

-- List complaints submitted by a student:
-- SELECT * FROM complaints WHERE student_id = '26MCAB59' ORDER BY created_at DESC;

