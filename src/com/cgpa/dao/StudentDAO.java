package com.cgpa.dao;

import com.cgpa.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link Student} entities.
 */
public class StudentDAO {

    /**
     * Inserts a new student into the database.
     * @return the generated student_id, or -1 on failure.
     */
    public int addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (name, student_code) VALUES (?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getStudentCode());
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
     * Finds a student by their unique student code.
     * @return the {@link Student}, or {@code null} if not found.
     */
    public Student getStudentByCode(String studentCode) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_code = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, studentCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("student_code")
                    );
                }
            }
        }
        return null;
    }

    /**
     * Returns all students in the database.
     */
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY name";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                students.add(new Student(
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("student_code")
                ));
            }
        }
        return students;
    }

    /**
     * Deletes a student (and their grades via ON DELETE CASCADE).
     * @return true if a row was deleted.
     */
    public boolean deleteStudent(String studentCode) throws SQLException {
        String sql = "DELETE FROM students WHERE student_code = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, studentCode);
            return ps.executeUpdate() > 0;
        }
    }
}

