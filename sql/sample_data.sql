-- =============================================================
-- CGPA Calculator — Sample / Seed Data
-- File   : sql/sample_data.sql
-- Usage  : Optional. Run AFTER schema.sql to populate test data.
--          mysql -u root -p cgpa_db < sql/sample_data.sql
-- =============================================================

USE cgpa_db;

-- Students
INSERT IGNORE INTO students (name, student_code) VALUES
    ('Alice Johnson',  'S101'),
    ('Bob Smith',      'S102'),
    ('Carol Williams', 'S103');

-- Courses
INSERT IGNORE INTO courses (course_code, course_name, credit_hours) VALUES
    ('CS101', 'Introduction to Programming',    3.0),
    ('CS102', 'Data Structures & Algorithms',   3.0),
    ('MATH101','Calculus I',                    4.0),
    ('ENG101', 'Technical English',             2.0),
    ('CS201', 'Database Management Systems',    3.0);

-- Grades for Alice (S101)
INSERT IGNORE INTO grades (student_id, course_id, grade_points)
SELECT s.student_id, c.course_id, gp
FROM (
    SELECT 'S101' AS sc, 'CS101'  AS cc, 3.75 AS gp UNION ALL
    SELECT 'S101',       'CS102',        3.30         UNION ALL
    SELECT 'S101',       'MATH101',      4.00         UNION ALL
    SELECT 'S101',       'ENG101',       3.70
) AS data
JOIN students s ON s.student_code = data.sc
JOIN courses  c ON c.course_code  = data.cc;

-- Grades for Bob (S102)
INSERT IGNORE INTO grades (student_id, course_id, grade_points)
SELECT s.student_id, c.course_id, gp
FROM (
    SELECT 'S102' AS sc, 'CS101',  2.70 AS gp UNION ALL
    SELECT 'S102',       'CS102',  3.00         UNION ALL
    SELECT 'S102',       'MATH101',2.30         UNION ALL
    SELECT 'S102',       'CS201',  2.70
) AS data
JOIN students s ON s.student_code = data.sc
JOIN courses  c ON c.course_code  = data.cc;

-- Grades for Carol (S103)
INSERT IGNORE INTO grades (student_id, course_id, grade_points)
SELECT s.student_id, c.course_id, gp
FROM (
    SELECT 'S103' AS sc, 'CS101',   4.00 AS gp UNION ALL
    SELECT 'S103',       'MATH101', 3.70        UNION ALL
    SELECT 'S103',       'ENG101',  4.00        UNION ALL
    SELECT 'S103',       'CS201',   3.30
) AS data
JOIN students s ON s.student_code = data.sc
JOIN courses  c ON c.course_code  = data.cc;

SELECT 'Sample data loaded successfully.' AS status;
