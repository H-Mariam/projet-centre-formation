-- Sample Data for Training Center Management System
USE training_center;

-- ============================================
-- TRAINERS (3 trainers as per test scenario)
-- ============================================

INSERT INTO trainers (first_name, last_name, email, phone, specialization) VALUES
('Jean', 'Dupont', 'jean.dupont@training.com', '0601020304', 'Programmation Java'),
('Marie', 'Martin', 'marie.martin@training.com', '0602030405', 'Développement Web'),
('Pierre', 'Bernard', 'pierre.bernard@training.com', '0603040506', 'Base de données');

-- ============================================
-- STUDENTS (5 students as per test scenario)
-- ============================================

INSERT INTO students (first_name, last_name, email, phone, enrollment_date) VALUES
('Alice', 'Dubois', 'alice.dubois@student.com', '0611223344', '2025-01-01'),
('Bob', 'Leroy', 'bob.leroy@student.com', '0612233445', '2025-01-01'),
('Claire', 'Moreau', 'claire.moreau@student.com', '0613244556', '2025-01-01'),
('David', 'Simon', 'david.simon@student.com', '0614255667', '2025-01-01'),
('Emma', 'Laurent', 'emma.laurent@student.com', '0615266778', '2025-01-01');

-- ============================================
-- ROOMS (2 rooms as per test scenario)
-- ============================================

INSERT INTO rooms (name, capacity, location, equipment) VALUES
('Salle A', 20, 'Bâtiment 1, Étage 2', 'Projecteur, Tableau blanc, 20 ordinateurs'),
('Salle B', 15, 'Bâtiment 1, Étage 3', 'Projecteur, Tableau blanc, 15 ordinateurs');

-- ============================================
-- MATERIALS (3 types as per test scenario)
-- ============================================

INSERT INTO materials (name, type, quantity, description) VALUES
('Ordinateur portable', 'HARDWARE', 25, 'Dell Latitude avec 16GB RAM'),
('Projecteur', 'HARDWARE', 5, 'Projecteur HD 1080p'),
('Kit Arduino', 'HARDWARE', 10, 'Kit de développement Arduino Uno');

-- ============================================
-- TIME SLOTS (Standard weekly schedule)
-- ============================================

-- Monday to Friday: 8:00-10:00, 10:00-12:00, 14:00-16:00, 16:00-18:00
INSERT INTO time_slots (day_of_week, start_time, end_time) VALUES
-- Monday
('MONDAY', '08:00:00', '10:00:00'),
('MONDAY', '10:00:00', '12:00:00'),
('MONDAY', '14:00:00', '16:00:00'),
('MONDAY', '16:00:00', '18:00:00'),
-- Tuesday
('TUESDAY', '08:00:00', '10:00:00'),
('TUESDAY', '10:00:00', '12:00:00'),
('TUESDAY', '14:00:00', '16:00:00'),
('TUESDAY', '16:00:00', '18:00:00'),
-- Wednesday
('WEDNESDAY', '08:00:00', '10:00:00'),
('WEDNESDAY', '10:00:00', '12:00:00'),
('WEDNESDAY', '14:00:00', '16:00:00'),
('WEDNESDAY', '16:00:00', '18:00:00'),
-- Thursday
('THURSDAY', '08:00:00', '10:00:00'),
('THURSDAY', '10:00:00', '12:00:00'),
('THURSDAY', '14:00:00', '16:00:00'),
('THURSDAY', '16:00:00', '18:00:00'),
-- Friday
('FRIDAY', '08:00:00', '10:00:00'),
('FRIDAY', '10:00:00', '12:00:00'),
('FRIDAY', '14:00:00', '16:00:00'),
('FRIDAY', '16:00:00', '18:00:00');

-- ============================================
-- TRAINER AVAILABILITY
-- ============================================

-- Jean Dupont: Available Monday-Friday, 8:00-18:00
INSERT INTO trainer_availability (trainer_id, day_of_week, start_time, end_time, is_available) VALUES
(1, 'MONDAY', '08:00:00', '18:00:00', TRUE),
(1, 'TUESDAY', '08:00:00', '18:00:00', TRUE),
(1, 'WEDNESDAY', '08:00:00', '18:00:00', TRUE),
(1, 'THURSDAY', '08:00:00', '18:00:00', TRUE),
(1, 'FRIDAY', '08:00:00', '18:00:00', TRUE);

-- Marie Martin: Available Monday-Thursday (not Friday)
INSERT INTO trainer_availability (trainer_id, day_of_week, start_time, end_time, is_available) VALUES
(2, 'MONDAY', '08:00:00', '18:00:00', TRUE),
(2, 'TUESDAY', '08:00:00', '18:00:00', TRUE),
(2, 'WEDNESDAY', '08:00:00', '18:00:00', TRUE),
(2, 'THURSDAY', '08:00:00', '18:00:00', TRUE);

-- Pierre Bernard: Available Tuesday-Friday, but not Monday afternoon
INSERT INTO trainer_availability (trainer_id, day_of_week, start_time, end_time, is_available) VALUES
(3, 'MONDAY', '08:00:00', '12:00:00', TRUE),
(3, 'TUESDAY', '08:00:00', '18:00:00', TRUE),
(3, 'WEDNESDAY', '08:00:00', '18:00:00', TRUE),
(3, 'THURSDAY', '08:00:00', '18:00:00', TRUE),
(3, 'FRIDAY', '08:00:00', '18:00:00', TRUE);

-- ============================================
-- TRAINING SESSIONS (10 sessions for test scenario 3)
-- ============================================

INSERT INTO training_sessions (title, description, duration_hours, trainer_id, room_id, max_students) VALUES
('Introduction à Java', 'Bases de la programmation Java', 2.0, 1, 1, 15),
('Java Avancé', 'Concepts avancés de Java', 2.0, 1, 1, 15),
('HTML/CSS Fondamentaux', 'Introduction au développement web', 2.0, 2, 2, 12),
('JavaScript Moderne', 'ES6+ et frameworks modernes', 2.0, 2, 2, 12),
('SQL et MySQL', 'Gestion de bases de données', 2.0, 3, 1, 15),
('Design de BD', 'Conception de bases de données', 2.0, 3, 1, 15),
('Programmation Orientée Objet', 'POO avec Java', 2.0, 1, 2, 12),
('React.js', 'Développement avec React', 2.0, 2, 1, 15),
('Optimisation SQL', 'Performance des requêtes', 2.0, 3, 2, 12),
('Projet Final', 'Projet intégré', 2.0, 1, 1, 15);

-- ============================================
-- SESSION MATERIALS
-- ============================================

INSERT INTO session_materials (session_id, material_id, quantity_needed) VALUES
(1, 1, 15), -- Java Intro needs 15 laptops
(2, 1, 15), -- Java Advanced needs 15 laptops
(3, 1, 12), -- HTML/CSS needs 12 laptops
(3, 2, 1),  -- HTML/CSS needs 1 projector
(4, 1, 12), -- JavaScript needs 12 laptops
(5, 1, 15), -- SQL needs 15 laptops
(6, 1, 15), -- DB Design needs 15 laptops
(7, 1, 12), -- OOP needs 12 laptops
(8, 1, 15), -- React needs 15 laptops
(9, 1, 12), -- SQL Optimization needs 12 laptops
(10, 1, 15); -- Final Project needs 15 laptops

-- ============================================
-- STUDENT GROUPS
-- ============================================

INSERT INTO student_groups (name, description) VALUES
('Groupe A', 'Étudiants débutants'),
('Groupe B', 'Étudiants avancés');

-- Assign students to groups
INSERT INTO student_group_members (group_id, student_id) VALUES
(1, 1), -- Alice in Group A
(1, 2), -- Bob in Group A
(1, 3), -- Claire in Group A
(2, 4), -- David in Group B
(2, 5); -- Emma in Group B

-- ============================================
-- TRAINER PREFERENCES (for optimization)
-- ============================================

-- Jean prefers morning sessions
INSERT INTO trainer_preferences (trainer_id, day_of_week, time_slot_id, preference_level) VALUES
(1, 'MONDAY', 1, 9),
(1, 'MONDAY', 2, 9),
(1, 'TUESDAY', 5, 9),
(1, 'TUESDAY', 6, 9);

-- Marie prefers afternoon sessions
INSERT INTO trainer_preferences (trainer_id, day_of_week, time_slot_id, preference_level) VALUES
(2, 'MONDAY', 3, 8),
(2, 'MONDAY', 4, 8),
(2, 'TUESDAY', 7, 8),
(2, 'TUESDAY', 8, 8);

-- Pierre has balanced preferences
INSERT INTO trainer_preferences (trainer_id, day_of_week, time_slot_id, preference_level) VALUES
(3, 'WEDNESDAY', 9, 7),
(3, 'WEDNESDAY', 10, 7),
(3, 'THURSDAY', 13, 7),
(3, 'THURSDAY', 14, 7);

-- ============================================
-- UNAVAILABLE SLOTS (for constraint testing)
-- ============================================

-- Salle A unavailable Monday 14:00-16:00 (maintenance)
INSERT INTO unavailable_slots (room_id, day_of_week, start_time, end_time, reason) VALUES
(1, 'MONDAY', '14:00:00', '16:00:00', 'Maintenance hebdomadaire');

-- ============================================
-- ENROLL STUDENTS IN SESSIONS
-- ============================================

-- Enroll Group A students in beginner sessions
INSERT INTO session_students (session_id, student_id) VALUES
(1, 1), (1, 2), (1, 3), -- Java Intro
(3, 1), (3, 2), (3, 3), -- HTML/CSS
(5, 1), (5, 2), (5, 3); -- SQL

-- Enroll Group B students in advanced sessions
INSERT INTO session_students (session_id, student_id) VALUES
(2, 4), (2, 5), -- Java Advanced
(4, 4), (4, 5), -- JavaScript
(7, 4), (7, 5); -- OOP
