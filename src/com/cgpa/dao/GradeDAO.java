package com.cgpa.dao;

import com.cgpa.model.Grade;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link Grade} entities.
 */
public class GradeDAO {

    /**
     * Records a grade for a student in a specific course.
     * If a record already exists for that student-course pair, it is updated.
     * @return the generated grade_id (or -1 if an update was performed).
     */
    public int addOrUpdateGrade(Grade grade) throws SQLException {
        // Check for an existing record
        String checkSql = "SELECT grade_id FROM grades WHERE student_id = ? AND course_id = ?";
        try (PreparedStatement check = DatabaseConnection.getConnection().prepareStatement(checkSql)) {
            check.setInt(1, grade.getStudentId());
            check.setInt(2, grade.getCourseId());
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    // Update existing
                    int existingId = rs.getInt("grade_id");
                    String updateSql = "UPDATE grades SET grade_points = ? WHERE grade_id = ?";
                    try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(updateSql)) {
                        ps.setDouble(1, grade.getGradePoints());
                        ps.setInt(2, existingId);
                        ps.executeUpdate();
                    }
                    return -1; // indicates update, not insert
                }
            }
        }

        // Insert new
        String insertSql = "INSERT INTO grades (student_id, course_id, grade_points) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, grade.getStudentId());
            ps.setInt(2, grade.getCourseId());
            ps.setDouble(3, grade.getGradePoints());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Returns all grades for a given student, enriched with course details.
     */
    public List<Grade> getGradesForStudent(int studentId) throws SQLException {
        List<Grade> grades = new ArrayList<>();
        String sql = """
                SELECT g.grade_id, g.student_id, g.course_id, g.grade_points,
                       c.course_name, c.course_code, c.credit_hours
                FROM grades g
                JOIN courses c ON g.course_id = c.course_id
                WHERE g.student_id = ?
                ORDER BY c.course_code
                """;
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Grade g = new Grade(
                        rs.getInt("grade_id"),
                        rs.getInt("student_id"),
                        rs.getInt("course_id"),
                        rs.getDouble("grade_points")
                    );
                    g.setCourseName(rs.getString("course_name"));
                    g.setCourseCode(rs.getString("course_code"));
                    g.setCreditHours(rs.getDouble("credit_hours"));
                    grades.add(g);
                }
            }
        }
        return grades;
    }

    /**
     * Deletes all grades for a student in a specific course.
     * @return true if a row was deleted.
     */
    public boolean deleteGrade(int studentId, int courseId) throws SQLException {
        String sql = "DELETE FROM grades WHERE student_id = ? AND course_id = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;
        }
    }
}
