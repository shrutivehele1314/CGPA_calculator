package com.cgpa.model;

public class Student {
    private int studentId;
    private String name;
    private String studentCode;

    public Student() {}

    public Student(String name, String studentCode) {
        this.name = name;
        this.studentCode = studentCode;
    }

    public Student(int studentId, String name, String studentCode) {
        this.studentId = studentId;
        this.name = name;
        this.studentCode = studentCode;
    }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    @Override
    public String toString() {
        return "Student{id=" + studentId + ", name='" + name + "', code='" + studentCode + "'}";
    }
}
