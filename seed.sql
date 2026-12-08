-- School Management System Database Schema & Seed Data (PostgreSQL)

-- Drop tables if they exist (for clean setup)
DROP TABLE IF EXISTS PASSWORD_RESETS CASCADE;
DROP TABLE IF EXISTS SETTINGS CASCADE;
DROP TABLE IF EXISTS NOTIFICATIONS CASCADE;
DROP TABLE IF EXISTS MARKS CASCADE;
DROP TABLE IF EXISTS DIARY_ENTRIES CASCADE;
DROP TABLE IF EXISTS ATTENDANCE CASCADE;
DROP TABLE IF EXISTS EXAMS CASCADE;
DROP TABLE IF EXISTS SUBJECTS CASCADE;
DROP TABLE IF EXISTS ENROLLMENTS CASCADE;
DROP TABLE IF EXISTS SECTIONS CASCADE;
DROP TABLE IF EXISTS CLASSES CASCADE;
DROP TABLE IF EXISTS ACADEMIC_YEARS CASCADE;
DROP TABLE IF EXISTS STUDENT_PARENTS CASCADE;
DROP TABLE IF EXISTS TEACHERS CASCADE;
DROP TABLE IF EXISTS PARENTS CASCADE;
DROP TABLE IF EXISTS STUDENTS CASCADE;
DROP TABLE IF EXISTS USERS CASCADE;

-- 1. USERS
CREATE TABLE USERS (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('ADMIN', 'TEACHER', 'PARENT'))
);

-- 2. STUDENTS
CREATE TABLE STUDENTS (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES USERS(id) ON DELETE CASCADE,
    admission_no VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    dob DATE NOT NULL
);

-- 3. PARENTS
CREATE TABLE PARENTS (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES USERS(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

-- 4. TEACHERS
CREATE TABLE TEACHERS (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES USERS(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

-- 5. STUDENT_PARENTS
CREATE TABLE STUDENT_PARENTS (
    student_id INT REFERENCES STUDENTS(id) ON DELETE CASCADE,
    parent_id INT REFERENCES PARENTS(id) ON DELETE CASCADE,
    relation VARCHAR(50) NOT NULL,
    PRIMARY KEY (student_id, parent_id)
);

-- 6. ACADEMIC_YEARS
CREATE TABLE ACADEMIC_YEARS (
    id SERIAL PRIMARY KEY,
    label VARCHAR(50) NOT NULL,
    starts_on DATE NOT NULL,
    ends_on DATE NOT NULL,
    is_current BOOLEAN DEFAULT FALSE
);

-- 7. CLASSES
CREATE TABLE CLASSES (
    id SERIAL PRIMARY KEY,
    year_id INT REFERENCES ACADEMIC_YEARS(id) ON DELETE CASCADE,
    name VARCHAR(50) NOT NULL
);

-- 8. SECTIONS
CREATE TABLE SECTIONS (
    id SERIAL PRIMARY KEY,
    class_id INT REFERENCES CLASSES(id) ON DELETE CASCADE,
    teacher_id INT REFERENCES TEACHERS(id) ON DELETE SET NULL,
    name VARCHAR(50) NOT NULL
);

-- 9. ENROLLMENTS
CREATE TABLE ENROLLMENTS (
    id SERIAL PRIMARY KEY,
    student_id INT REFERENCES STUDENTS(id) ON DELETE CASCADE,
    section_id INT REFERENCES SECTIONS(id) ON DELETE CASCADE,
    roll_no INT NOT NULL,
    CONSTRAINT unique_enrollment_roll UNIQUE (section_id, roll_no),
    CONSTRAINT unique_student_section UNIQUE (student_id, section_id)
);

-- 10. SUBJECTS
CREATE TABLE SUBJECTS (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) UNIQUE NOT NULL
);

-- 11. EXAMS
CREATE TABLE EXAMS (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    held_on DATE NOT NULL
);

-- 12. ATTENDANCE
CREATE TABLE ATTENDANCE (
    id SERIAL PRIMARY KEY,
    enrollment_id INT REFERENCES ENROLLMENTS(id) ON DELETE CASCADE,
    day DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PRESENT', 'ABSENT', 'LATE')),
    marked_by INT REFERENCES TEACHERS(id) ON DELETE SET NULL,
    CONSTRAINT unique_enrollment_day UNIQUE (enrollment_id, day)
);

-- 13. DIARY_ENTRIES
CREATE TABLE DIARY_ENTRIES (
    id SERIAL PRIMARY KEY,
    section_id INT REFERENCES SECTIONS(id) ON DELETE CASCADE,
    subject_id INT REFERENCES SUBJECTS(id) ON DELETE CASCADE,
    teacher_id INT REFERENCES TEACHERS(id) ON DELETE CASCADE,
    body TEXT NOT NULL,
    for_date DATE NOT NULL
);

-- 14. MARKS
CREATE TABLE MARKS (
    id SERIAL PRIMARY KEY,
    enrollment_id INT REFERENCES ENROLLMENTS(id) ON DELETE CASCADE,
    exam_id INT REFERENCES EXAMS(id) ON DELETE CASCADE,
    subject_id INT REFERENCES SUBJECTS(id) ON DELETE CASCADE,
    score NUMERIC(5, 2) NOT NULL,
    CONSTRAINT unique_mark_entry UNIQUE (enrollment_id, exam_id, subject_id)
);

-- 15. NOTIFICATIONS
CREATE TABLE NOTIFICATIONS (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES USERS(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL CHECK (type IN ('ALERT', 'CIRCULAR')),
    title VARCHAR(255) NOT NULL,
    body TEXT,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 16. SETTINGS
CREATE TABLE SETTINGS (
    key VARCHAR(100) PRIMARY KEY,
    value TEXT NOT NULL
);

-- 17. PASSWORD_RESETS
CREATE TABLE PASSWORD_RESETS (
    id SERIAL PRIMARY KEY,
    user_id INT REFERENCES USERS(id) ON DELETE CASCADE,
    code_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE
);

-- ========================================================
-- SEED DATA
-- ========================================================

-- Settings
INSERT INTO SETTINGS (key, value) VALUES
('school_name', 'BRAC Rural High School'),
('school_phone', '+1-800-555-0199');

-- Academic Year (Current: 2025-2026)
INSERT INTO ACADEMIC_YEARS (label, starts_on, ends_on, is_current) VALUES
('2025-2026', '2025-04-01', '2026-03-31', TRUE);

-- Admin User (Password: admin123 hashed with bcrypt representation)
INSERT INTO USERS (email, password_hash, role) VALUES
('admin@school.com', '$2a$10$wT3w8fK9K8xZ1v5e8w2rU.XQ5mK1o9Z2w8e5r8u2i4o6p8a0s2d4f', 'ADMIN');

-- Teachers Users (Password: teacher123)
INSERT INTO USERS (email, password_hash, role) VALUES
('sarah.johnson@school.com', '$2a$10$wT3w8fK9K8xZ1v5e8w2rU.XQ5mK1o9Z2w8e5r8u2i4o6p8a0s2d4f', 'TEACHER'),
('robert.smith@school.com', '$2a$10$wT3w8fK9K8xZ1v5e8w2rU.XQ5mK1o9Z2w8e5r8u2i4o6p8a0s2d4f', 'TEACHER');

INSERT INTO TEACHERS (user_id, name, phone) VALUES
(2, 'Sarah Johnson', '+1-555-0101'),
(3, 'Robert Smith', '+1-555-0102');

-- Classes (Class 1 to 5)
INSERT INTO CLASSES (year_id, name) VALUES
(1, 'Class 1'),
(1, 'Class 2'),
(1, 'Class 3'),
(1, 'Class 4'),
(1, 'Class 5');

-- Sections (1-A, 2-A, 3-A, 4-A, 5-A, 5-B)
INSERT INTO SECTIONS (class_id, teacher_id, name) VALUES
(1, NULL, '1-A'),
(2, NULL, '2-A'),
(3, NULL, '3-A'),
(4, NULL, '4-A'),
(5, 1, '5-A'),
(5, 2, '5-B');

-- Subjects (Mathematics, Science, English)
INSERT INTO SUBJECTS (name, code) VALUES
('Mathematics', 'MATH101'),
('Science', 'SCI101'),
('English', 'ENG101');

-- Exams
INSERT INTO EXAMS (name, held_on) VALUES
('Midterm Exam', '2025-10-15'),
('Final Exam', '2026-03-10');

-- Parent User & Profile (Password: parent123)
INSERT INTO USERS (email, password_hash, role) VALUES
('parent.sharma@example.com', '$2a$10$wT3w8fK9K8xZ1v5e8w2rU.XQ5mK1o9Z2w8e5r8u2i4o6p8a0s2d4f', 'PARENT');

INSERT INTO PARENTS (user_id, name, phone) VALUES
(4, 'Rajesh Sharma', '+1-555-0144');

-- Student User & Profile (Password: student123)
INSERT INTO USERS (email, password_hash, role) VALUES
('aisha.sharma@school.com', '$2a$10$wT3w8fK9K8xZ1v5e8w2rU.XQ5mK1o9Z2w8e5r8u2i4o6p8a0s2d4f', 'STUDENT'),
('rahul.verma@school.com', '$2a$10$wT3w8fK9K8xZ1v5e8w2rU.XQ5mK1o9Z2w8e5r8u2i4o6p8a0s2d4f', 'STUDENT'),
('priya.patel@school.com', '$2a$10$wT3w8fK9K8xZ1v5e8w2rU.XQ5mK1o9Z2w8e5r8u2i4o6p8a0s2d4f', 'STUDENT');

INSERT INTO STUDENTS (user_id, admission_no, name, dob) VALUES
(5, 'ADM2025001', 'Aisha Sharma', '2014-05-12'),
(6, 'ADM2025002', 'Rahul Verma', '2014-08-20'),
(7, 'ADM2025003', 'Priya Patel', '2014-11-03');

-- Link Parent & Student
INSERT INTO STUDENT_PARENTS (student_id, parent_id, relation) VALUES
(1, 1, 'Father');

-- Enrollments for Class 5-B (section_id = 2)
INSERT INTO ENROLLMENTS (student_id, section_id, roll_no) VALUES
(1, 2, 101),
(2, 2, 102),
(3, 1, 201);

-- Attendance Seed
INSERT INTO ATTENDANCE (enrollment_id, day, status, marked_by) VALUES
(1, '2025-11-01', 'PRESENT', 2),
(1, '2025-11-02', 'PRESENT', 2),
(1, '2025-11-03', 'ABSENT', 2),
(1, '2025-11-04', 'PRESENT', 2),
(2, '2025-11-04', 'PRESENT', 2),
(3, '2025-11-04', 'LATE', 1);

-- Diary Entries Seed
INSERT INTO DIARY_ENTRIES (section_id, subject_id, teacher_id, body, for_date) VALUES
(2, 1, 2, 'Complete Exercise 4.2 questions 1 to 5 from chapter fractions in your workbook.', '2025-11-04'),
(2, 2, 2, 'Read Chapter 3: Photosynthesis and prepare short notes for class discussion.', '2025-11-04');

-- Marks Seed
INSERT INTO MARKS (enrollment_id, exam_id, subject_id, score) VALUES
(1, 1, 1, 95.0),
(1, 1, 2, 88.0),
(1, 1, 3, 91.0),
(1, 1, 4, 85.0),
(2, 1, 1, 78.0),
(2, 1, 2, 82.0);

-- Notifications Seed
INSERT INTO NOTIFICATIONS (user_id, type, title, body, is_read) VALUES
(4, 'ALERT', 'Student Absent Alert', 'Your child Aisha Sharma was marked ABSENT on 2025-11-03.', FALSE),
(4, 'CIRCULAR', 'Annual Sports Day Announcement', 'Annual sports day will be held on December 15. All parents are cordially invited.', FALSE),
(5, 'CIRCULAR', 'Annual Sports Day Announcement', 'Annual sports day will be held on December 15. All parents are cordially invited.', FALSE);
