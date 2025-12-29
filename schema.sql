-- Training Center Management System - Database Schema
-- MySQL Database

DROP DATABASE IF EXISTS training_center;
CREATE DATABASE training_center CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE training_center;

-- ============================================
-- ENTITY TABLES
-- ============================================

-- Trainers/Formateurs
CREATE TABLE trainers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    specialization VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_name (last_name, first_name)
) ENGINE=InnoDB;

-- Students/Étudiants
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    enrollment_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_name (last_name, first_name)
) ENGINE=InnoDB;

-- Rooms/Salles
CREATE TABLE rooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    capacity INT NOT NULL,
    location VARCHAR(255),
    equipment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_name (name),
    INDEX idx_capacity (capacity)
) ENGINE=InnoDB;

-- Materials/Matériel
CREATE TABLE materials (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_type (type),
    INDEX idx_name (name)
) ENGINE=InnoDB;

-- ============================================
-- TRAINING SESSIONS
-- ============================================

CREATE TABLE training_sessions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    duration_hours DECIMAL(4,2) NOT NULL,
    trainer_id INT,
    room_id INT,
    max_students INT DEFAULT 20,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trainer_id) REFERENCES trainers(id) ON DELETE SET NULL,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE SET NULL,
    INDEX idx_trainer (trainer_id),
    INDEX idx_room (room_id)
) ENGINE=InnoDB;

-- Session Materials (Many-to-Many)
CREATE TABLE session_materials (
    session_id INT NOT NULL,
    material_id INT NOT NULL,
    quantity_needed INT DEFAULT 1,
    PRIMARY KEY (session_id, material_id),
    FOREIGN KEY (session_id) REFERENCES training_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (material_id) REFERENCES materials(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Session Students (Many-to-Many)
CREATE TABLE session_students (
    session_id INT NOT NULL,
    student_id INT NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (session_id, student_id),
    FOREIGN KEY (session_id) REFERENCES training_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================
-- SCHEDULING
-- ============================================

-- Time Slots Definition
CREATE TABLE time_slots (
    id INT PRIMARY KEY AUTO_INCREMENT,
    day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    INDEX idx_day (day_of_week),
    INDEX idx_time (start_time, end_time)
) ENGINE=InnoDB;

-- Weekly Schedule
CREATE TABLE weekly_schedule (
    id INT PRIMARY KEY AUTO_INCREMENT,
    session_id INT NOT NULL,
    time_slot_id INT NOT NULL,
    week_number INT NOT NULL,
    year INT NOT NULL,
    status ENUM('SCHEDULED', 'CONFIRMED', 'CANCELLED', 'COMPLETED') DEFAULT 'SCHEDULED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES training_sessions(id) ON DELETE CASCADE,
    FOREIGN KEY (time_slot_id) REFERENCES time_slots(id) ON DELETE CASCADE,
    UNIQUE KEY unique_schedule (session_id, time_slot_id, week_number, year),
    INDEX idx_week (week_number, year),
    INDEX idx_status (status)
) ENGINE=InnoDB;

-- ============================================
-- CONSTRAINTS
-- ============================================

-- Trainer Availability
CREATE TABLE trainer_availability (
    id INT PRIMARY KEY AUTO_INCREMENT,
    trainer_id INT NOT NULL,
    day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (trainer_id) REFERENCES trainers(id) ON DELETE CASCADE,
    INDEX idx_trainer (trainer_id),
    INDEX idx_day (day_of_week)
) ENGINE=InnoDB;

-- Fixed Unavailable Slots (for rooms or general)
CREATE TABLE unavailable_slots (
    id INT PRIMARY KEY AUTO_INCREMENT,
    room_id INT,
    day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    reason VARCHAR(255),
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    INDEX idx_room (room_id),
    INDEX idx_day (day_of_week)
) ENGINE=InnoDB;

-- Student Groups (for compatibility)
CREATE TABLE student_groups (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Student Group Members
CREATE TABLE student_group_members (
    group_id INT NOT NULL,
    student_id INT NOT NULL,
    PRIMARY KEY (group_id, student_id),
    FOREIGN KEY (group_id) REFERENCES student_groups(id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================
-- PREFERENCES
-- ============================================

-- Trainer Preferences
CREATE TABLE trainer_preferences (
    id INT PRIMARY KEY AUTO_INCREMENT,
    trainer_id INT NOT NULL,
    day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'),
    time_slot_id INT,
    preference_level INT DEFAULT 5 CHECK (preference_level BETWEEN 1 AND 10),
    FOREIGN KEY (trainer_id) REFERENCES trainers(id) ON DELETE CASCADE,
    FOREIGN KEY (time_slot_id) REFERENCES time_slots(id) ON DELETE CASCADE,
    INDEX idx_trainer (trainer_id)
) ENGINE=InnoDB;

-- Student Preferences
CREATE TABLE student_preferences (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    day_of_week ENUM('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'),
    time_slot_id INT,
    preference_level INT DEFAULT 5 CHECK (preference_level BETWEEN 1 AND 10),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (time_slot_id) REFERENCES time_slots(id) ON DELETE CASCADE,
    INDEX idx_student (student_id)
) ENGINE=InnoDB;

-- ============================================
-- CONFLICTS & STATISTICS
-- ============================================

-- Detected Conflicts
CREATE TABLE schedule_conflicts (
    id INT PRIMARY KEY AUTO_INCREMENT,
    schedule_id_1 INT NOT NULL,
    schedule_id_2 INT,
    conflict_type ENUM('ROOM', 'TRAINER', 'STUDENT', 'MATERIAL', 'TIME') NOT NULL,
    description TEXT,
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    resolved BOOLEAN DEFAULT FALSE,
    detected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (schedule_id_1) REFERENCES weekly_schedule(id) ON DELETE CASCADE,
    FOREIGN KEY (schedule_id_2) REFERENCES weekly_schedule(id) ON DELETE CASCADE,
    INDEX idx_resolved (resolved),
    INDEX idx_type (conflict_type)
) ENGINE=InnoDB;

-- Statistics Cache
CREATE TABLE statistics (
    id INT PRIMARY KEY AUTO_INCREMENT,
    stat_type VARCHAR(50) NOT NULL,
    stat_key VARCHAR(100),
    stat_value DECIMAL(10,2),
    week_number INT,
    year INT,
    calculated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_type (stat_type),
    INDEX idx_week (week_number, year)
) ENGINE=InnoDB;
