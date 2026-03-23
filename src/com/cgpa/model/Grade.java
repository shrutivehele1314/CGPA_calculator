package com.cgpa.model;

public class Grade {
    private int gradeId;
    private int studentId;
    private int courseId;
    private double gradePoints;

    // For display purposes
    private String courseName;
    private String courseCode;
    private double creditHours;

    public Grade() {}

    public Grade(int studentId, int courseId, double gradePoints) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.gradePoints = gradePoints;
    }

    public Grade(int gradeId, int studentId, int courseId, double gradePoints) {
        this.gradeId = gradeId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.gradePoints = gradePoints;
    }

    public int getGradeId() { return gradeId; }
    public void setGradeId(int gradeId) { this.gradeId = gradeId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public double getGradePoints() { return gradePoints; }
    public void setGradePoints(double gradePoints) { this.gradePoints = gradePoints; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public double getCreditHours() { return creditHours; }
    public void setCreditHours(double creditHours) { this.creditHours = creditHours; }

    /**
     * Returns the letter grade corresponding to the grade points.
     */
    public String getLetterGrade() {
        if (gradePoints >= 4.0) return "A";
        else if (gradePoints >= 3.7) return "A-";
        else if (gradePoints >= 3.3) return "B+";
        else if (gradePoints >= 3.0) return "B";
        else if (gradePoints >= 2.7) return "B-";
        else if (gradePoints >= 2.3) return "C+";
        else if (gradePoints >= 2.0) return "C";
        else if (gradePoints >= 1.7) return "C-";
        else if (gradePoints >= 1.3) return "D+";
        else if (gradePoints >= 1.0) return "D";
        else return "F";
    }

    @Override
    public String toString() {
        return "Grade{gradeId=" + gradeId + ", studentId=" + studentId +
               ", courseId=" + courseId + ", gradePoints=" + gradePoints + "}";
    }
}
