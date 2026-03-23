package com.cgpa.service;

import com.cgpa.dao.CourseDAO;
import com.cgpa.dao.GradeDAO;
import com.cgpa.dao.StudentDAO;
import com.cgpa.model.Course;
import com.cgpa.model.Grade;
import com.cgpa.model.Student;

import java.sql.SQLException;
import java.util.List;

/**
 * Business-logic layer: validates inputs, orchestrates DAOs, and
 * implements the CGPA calculation algorithm.
 */
public class CGPAService {

    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseDAO  courseDAO  = new CourseDAO();
    private final GradeDAO   gradeDAO   = new GradeDAO();

    // -------------------------------------------------------
    // Student operations
    // -------------------------------------------------------

    public Student addStudent(String name, String studentCode) throws ServiceException {
        validate(name, "Student name");
        validate(studentCode, "Student code");
        try {
            if (studentDAO.getStudentByCode(studentCode) != null) {
                throw new ServiceException("A student with code '" + studentCode + "' already exists.");
            }
            Student s = new Student(name.trim(), studentCode.trim().toUpperCase());
            int id = studentDAO.addStudent(s);
            if (id < 0) throw new ServiceException("Failed to add student.");
            s.setStudentId(id);
            return s;
        } catch (SQLException e) {
            throw new ServiceException("Database error while adding student: " + e.getMessage(), e);
        }
    }

    public Student getStudent(String studentCode) throws ServiceException {
        validate(studentCode, "Student code");
        try {
            Student s = studentDAO.getStudentByCode(studentCode.trim().toUpperCase());
            if (s == null) throw new ServiceException("No student found with code '" + studentCode + "'.");
            return s;
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage(), e);
        }
    }

    public List<Student> getAllStudents() throws ServiceException {
        try {
            return studentDAO.getAllStudents();
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage(), e);
        }
    }

    public void deleteStudent(String studentCode) throws ServiceException {
        try {
            boolean deleted = studentDAO.deleteStudent(studentCode.trim().toUpperCase());
            if (!deleted) throw new ServiceException("No student found with code '" + studentCode + "'.");
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // Course operations
    // -------------------------------------------------------

    public Course addCourse(String courseCode, String courseName, double creditHours) throws ServiceException {
        validate(courseCode, "Course code");
        validate(courseName, "Course name");
        if (creditHours <= 0) throw new ServiceException("Credit hours must be greater than 0.");
        try {
            if (courseDAO.getCourseByCode(courseCode) != null) {
                throw new ServiceException("A course with code '" + courseCode + "' already exists.");
            }
            Course c = new Course(courseCode.trim().toUpperCase(), courseName.trim(), creditHours);
            int id = courseDAO.addCourse(c);
            if (id < 0) throw new ServiceException("Failed to add course.");
            c.setCourseId(id);
            return c;
        } catch (SQLException e) {
            throw new ServiceException("Database error while adding course: " + e.getMessage(), e);
        }
    }

    public Course getCourse(String courseCode) throws ServiceException {
        validate(courseCode, "Course code");
        try {
            Course c = courseDAO.getCourseByCode(courseCode.trim().toUpperCase());
            if (c == null) throw new ServiceException("No course found with code '" + courseCode + "'.");
            return c;
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage(), e);
        }
    }

    public List<Course> getAllCourses() throws ServiceException {
        try {
            return courseDAO.getAllCourses();
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage(), e);
        }
    }

    public void deleteCourse(String courseCode) throws ServiceException {
        try {
            boolean deleted = courseDAO.deleteCourse(courseCode.trim().toUpperCase());
            if (!deleted) throw new ServiceException("No course found with code '" + courseCode + "'.");
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // Grade operations
    // -------------------------------------------------------

    /**
     * Records a grade for {@code studentCode} in {@code courseCode}.
     * Accepts either a numeric grade point (0.0–4.0) or a letter grade (A, B+, …).
     */
    public void recordGrade(String studentCode, String courseCode, String gradeInput) throws ServiceException {
        Student s = getStudent(studentCode);
        Course  c = getCourse(courseCode);
        double gradePoints = parseGrade(gradeInput);
        if (gradePoints < 0.0 || gradePoints > 4.0) {
            throw new ServiceException("Grade points must be between 0.0 and 4.0.");
        }
        try {
            Grade grade = new Grade(s.getStudentId(), c.getCourseId(), gradePoints);
            gradeDAO.addOrUpdateGrade(grade);
        } catch (SQLException e) {
            throw new ServiceException("Database error while recording grade: " + e.getMessage(), e);
        }
    }

    public List<Grade> getGradesForStudent(String studentCode) throws ServiceException {
        Student s = getStudent(studentCode);
        try {
            return gradeDAO.getGradesForStudent(s.getStudentId());
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage(), e);
        }
    }

    public void deleteGrade(String studentCode, String courseCode) throws ServiceException {
        Student s = getStudent(studentCode);
        Course  c = getCourse(courseCode);
        try {
            boolean deleted = gradeDAO.deleteGrade(s.getStudentId(), c.getCourseId());
            if (!deleted) throw new ServiceException("No grade record found for that student/course pair.");
        } catch (SQLException e) {
            throw new ServiceException("Database error: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // CGPA calculation
    // -------------------------------------------------------

    /**
     * Calculates and returns the CGPA for the given student code.
     * CGPA = Σ(grade_points × credit_hours) / Σ(credit_hours)
     */
    public double calculateCGPA(String studentCode) throws ServiceException {
        List<Grade> grades = getGradesForStudent(studentCode);
        if (grades.isEmpty()) {
            throw new ServiceException("No grades found for student '" + studentCode + "'. Cannot calculate CGPA.");
        }
        double totalWeightedPoints = 0.0;
        double totalCreditHours    = 0.0;
        for (Grade g : grades) {
            totalWeightedPoints += g.getGradePoints() * g.getCreditHours();
            totalCreditHours    += g.getCreditHours();
        }
        if (totalCreditHours == 0) {
            throw new ServiceException("Total credit hours is 0. Cannot compute CGPA.");
        }
        return totalWeightedPoints / totalCreditHours;
    }

    // -------------------------------------------------------
    // Grading scale helper
    // -------------------------------------------------------

    /**
     * Converts a letter grade or numeric string to grade points on a 4.0 scale.
     */
    public static double parseGrade(String input) throws ServiceException {
        if (input == null || input.isBlank()) throw new ServiceException("Grade input cannot be empty.");
        String trimmed = input.trim().toUpperCase();
        return switch (trimmed) {
            case "A",  "A+"       -> 4.0;
            case "A-"             -> 3.7;
            case "B+"             -> 3.3;
            case "B"              -> 3.0;
            case "B-"             -> 2.7;
            case "C+"             -> 2.3;
            case "C"              -> 2.0;
            case "C-"             -> 1.7;
            case "D+"             -> 1.3;
            case "D"              -> 1.0;
            case "F"              -> 0.0;
            default -> {
                try {
                    yield Double.parseDouble(trimmed);
                } catch (NumberFormatException e) {
                    throw new ServiceException(
                        "Invalid grade '" + input + "'. Enter a letter grade (A, B+, C-, …) or a numeric value (0.0–4.0).");
                }
            }
        };
    }

    // -------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------

    private void validate(String value, String fieldName) throws ServiceException {
        if (value == null || value.isBlank()) {
            throw new ServiceException(fieldName + " cannot be empty.");
        }
    }
}
