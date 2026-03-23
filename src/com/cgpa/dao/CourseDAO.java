package com.cgpa.dao;

import com.cgpa.model.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link Course} entities.
 */
public class CourseDAO {

    /**
     * Inserts a new course into the database.
     * @return the generated course_id, or -1 on failure.
     */
    public int addCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (course_code, course_name, credit_hours) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setDouble(3, course.getCreditHours());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    /**
     * Finds a course by its unique course code.
     * @return the {@link Course}, or {@code null} if not found.
     */
    public Course getCourseByCode(String courseCode) throws SQLException {
        String sql = "SELECT * FROM courses WHERE course_code = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Course(
                        rs.getInt("course_id"),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        rs.getDouble("credit_hours")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Returns all courses in the database.
     */
    public List<Course> getAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY course_code";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                courses.add(new Course(
                    rs.getInt("course_id"),
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getDouble("credit_hours")
                ));
            }
        }
        return courses;
    }

    /**
     * Deletes a course by its course code.
     * @return true if a row was deleted.
     */
    public boolean deleteCourse(String courseCode) throws SQLException {
        String sql = "DELETE FROM courses WHERE course_code = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, courseCode);
            return ps.executeUpdate() > 0;
        }
    }
}
