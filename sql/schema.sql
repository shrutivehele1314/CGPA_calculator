-- =============================================================
-- CGPA Calculator — Database Schema
-- File   : sql/schema.sql
-- Author : CGPA Calculator Project
-- Usage  : Run this script once to create the database and tables.
--          mysql -u root -p < sql/schema.sql
-- =============================================================

-- Create and select the database
CREATE DATABASE IF NOT EXISTS cgpa_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cgpa_db;

-- -------------------------------------------------------------
-- Table: students
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS students (
    student_id   INT           NOT NULL AUTO_INCREMENT,
    name         VARCHAR(100)  NOT NULL,
    student_code VARCHAR(20)   NOT NULL,
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_students PRIMARY KEY (student_id),
    CONSTRAINT uq_student_code UNIQUE (student_code)
) ENGINE=InnoDB;

-- -------------------------------------------------------------
-- Table: courses
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS courses (
    course_id    INT           NOT NULL AUTO_INCREMENT,
    course_code  VARCHAR(20)   NOT NULL,
    course_name  VARCHAR(100)  NOT NULL,
    credit_hours DECIMAL(4,1)  NOT NULL,
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_courses PRIMARY KEY (course_id),
    CONSTRAINT uq_course_code UNIQUE (course_code),
    CONSTRAINT chk_credit_hours CHECK (credit_hours > 0)
) ENGINE=InnoDB;

-- -------------------------------------------------------------
-- Table: grades
-- Stores the grade points earned by a student in a course.
-- ON DELETE CASCADE keeps referential integrity automatically.
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS grades (
    grade_id     INT           NOT NULL AUTO_INCREMENT,
    student_id   INT           NOT NULL,
    course_id    INT           NOT NULL,
    grade_points DECIMAL(4,2)  NOT NULL,
    recorded_at  TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_grades          PRIMARY KEY (grade_id),
    CONSTRAINT fk_grades_student  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    CONSTRAINT fk_grades_course   FOREIGN KEY (course_id)  REFERENCES courses(course_id)  ON DELETE CASCADE,
    CONSTRAINT uq_student_course  UNIQUE (student_id, course_id),
    CONSTRAINT chk_grade_points   CHECK (grade_points >= 0.00 AND grade_points <= 4.00)
) ENGINE=InnoDB;
