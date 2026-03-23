package com.cgpa.ui;

import com.cgpa.dao.DatabaseConnection;
import com.cgpa.model.Course;
import com.cgpa.model.Grade;
import com.cgpa.model.Student;
import com.cgpa.service.CGPAService;
import com.cgpa.service.ServiceException;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based user interface for the CGPA Calculator application.
 */
public class ConsoleUI {

    private static final String SEPARATOR = "=".repeat(55);
    private static final String THIN_SEP  = "-".repeat(55);

    private final CGPAService service = new CGPAService();
    private final Scanner scanner = new Scanner(System.in);

    // -------------------------------------------------------
    // Entry point
    // -------------------------------------------------------

    public void start() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter your choice: ", 0, 9);
            System.out.println();
            switch (choice) {
                case 1  -> addStudent();
                case 2  -> addCourse();
                case 3  -> recordGrade();
                case 4  -> calculateCGPA();
                case 5  -> viewAllStudents();
                case 6  -> viewAllCourses();
                case 7  -> viewStudentReport();
                case 8  -> deleteMenu();
                case 9  -> showGradingScale();
                case 0  -> running = false;
            }
            if (running) pauseForEnter();
        }
        System.out.println("\nThank you for using the CGPA Calculator. Goodbye!");
        DatabaseConnection.closeConnection();
        scanner.close();
    }

    // -------------------------------------------------------
    // Menu printers
    // -------------------------------------------------------

    private void printBanner() {
        System.out.println(SEPARATOR);
        System.out.println("       CGPA CALCULATOR — Console Edition");
        System.out.println(SEPARATOR);
    }

    private void printMainMenu() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("  MAIN MENU");
        System.out.println(THIN_SEP);
        System.out.println("  1. Add New Student");
        System.out.println("  2. Add New Course");
        System.out.println("  3. Record / Update Grade");
        System.out.println("  4. Calculate CGPA for Student");
        System.out.println("  5. View All Students");
        System.out.println("  6. View All Courses");
        System.out.println("  7. View Detailed Student Report");
        System.out.println("  8. Delete Record");
        System.out.println("  9. Grading Scale Reference");
        System.out.println("  0. Exit");
        System.out.println(SEPARATOR);
    }

    // -------------------------------------------------------
    // Feature handlers
    // -------------------------------------------------------

    private void addStudent() {
        System.out.println("[ ADD NEW STUDENT ]");
        String name = readString("Enter student name       : ");
        String code = readString("Enter student code (e.g. S101) : ");
        try {
            Student s = service.addStudent(name, code);
            success("Student '" + s.getName() + "' (" + s.getStudentCode() + ") added successfully. [ID=" + s.getStudentId() + "]");
        } catch (ServiceException e) {
            error(e.getMessage());
        }
    }

    private void addCourse() {
        System.out.println("[ ADD NEW COURSE ]");
        String code  = readString("Enter course code (e.g. CS101)   : ");
        String name  = readString("Enter course name                 : ");
        double credits = readDouble("Enter credit hours (e.g. 3.0)     : ", 0.5, 10.0);
        try {
            Course c = service.addCourse(code, name, credits);
            success("Course '" + c.getCourseName() + "' (" + c.getCourseCode() + ") added successfully. [ID=" + c.getCourseId() + "]");
        } catch (ServiceException e) {
            error(e.getMessage());
        }
    }

    private void recordGrade() {
        System.out.println("[ RECORD / UPDATE GRADE ]");
        System.out.println("  (Grade input can be a letter grade like A, B+, C- or a");
        System.out.println("   numeric grade point between 0.0 and 4.0)");
        String studentCode = readString("Enter student code : ");
        String courseCode  = readString("Enter course code  : ");
        String gradeInput  = readString("Enter grade        : ");
        try {
            service.recordGrade(studentCode, courseCode, gradeInput);
            success("Grade recorded successfully for " + studentCode.toUpperCase() + " in " + courseCode.toUpperCase() + ".");
        } catch (ServiceException e) {
            error(e.getMessage());
        }
    }

    private void calculateCGPA() {
        System.out.println("[ CALCULATE CGPA ]");
        String studentCode = readString("Enter student code : ");
        try {
            Student s = service.getStudent(studentCode);
            List<Grade> grades = service.getGradesForStudent(studentCode);
            double cgpa = service.calculateCGPA(studentCode);

            System.out.println("\n" + SEPARATOR);
            System.out.printf("  Student : %-30s [%s]%n", s.getName(), s.getStudentCode());
            System.out.println(THIN_SEP);
            System.out.printf("  %-30s %8s %10s%n", "Course", "Credits", "GP");
            System.out.println(THIN_SEP);
            double totalCredits = 0;
            for (Grade g : grades) {
                System.out.printf("  %-30s %8.1f %10.2f  (%s)%n",
                    g.getCourseName() + " (" + g.getCourseCode() + ")",
                    g.getCreditHours(), g.getGradePoints(), g.getLetterGrade());
                totalCredits += g.getCreditHours();
            }
            System.out.println(THIN_SEP);
            System.out.printf("  %-30s %8.1f%n", "Total Credit Hours", totalCredits);
            System.out.printf("  %-30s %8.2f%n", "CGPA", cgpa);
            System.out.println("  Classification : " + cgpaClassification(cgpa));
            System.out.println(SEPARATOR);
        } catch (ServiceException e) {
            error(e.getMessage());
        }
    }

    private void viewAllStudents() {
        System.out.println("[ ALL STUDENTS ]");
        try {
            List<Student> students = service.getAllStudents();
            if (students.isEmpty()) {
                System.out.println("  No students found.");
                return;
            }
            System.out.printf("  %-6s %-25s %-15s%n", "ID", "Name", "Code");
            System.out.println(THIN_SEP);
            for (Student s : students) {
                System.out.printf("  %-6d %-25s %-15s%n", s.getStudentId(), s.getName(), s.getStudentCode());
            }
        } catch (ServiceException e) {
            error(e.getMessage());
        }
    }

    private void viewAllCourses() {
        System.out.println("[ ALL COURSES ]");
        try {
            List<Course> courses = service.getAllCourses();
            if (courses.isEmpty()) {
                System.out.println("  No courses found.");
                return;
            }
            System.out.printf("  %-6s %-10s %-30s %s%n", "ID", "Code", "Name", "Credits");
            System.out.println(THIN_SEP);
            for (Course c : courses) {
                System.out.printf("  %-6d %-10s %-30s %.1f%n",
                    c.getCourseId(), c.getCourseCode(), c.getCourseName(), c.getCreditHours());
            }
        } catch (ServiceException e) {
            error(e.getMessage());
        }
    }

    private void viewStudentReport() {
        System.out.println("[ STUDENT GRADE REPORT ]");
        String studentCode = readString("Enter student code : ");
        try {
            Student s = service.getStudent(studentCode);
            List<Grade> grades = service.getGradesForStudent(studentCode);

            System.out.println("\n" + SEPARATOR);
            System.out.printf("  Student : %s (%s)%n", s.getName(), s.getStudentCode());
            System.out.println(THIN_SEP);
            if (grades.isEmpty()) {
                System.out.println("  No grades recorded yet.");
            } else {
                System.out.printf("  %-10s %-28s %7s %6s %7s%n", "Code", "Course Name", "Credits", "GP", "Grade");
                System.out.println(THIN_SEP);
                for (Grade g : grades) {
                    System.out.printf("  %-10s %-28s %7.1f %6.2f %7s%n",
                        g.getCourseCode(), g.getCourseName(),
                        g.getCreditHours(), g.getGradePoints(), g.getLetterGrade());
                }
                System.out.println(THIN_SEP);
                double cgpa = service.calculateCGPA(studentCode);
                System.out.printf("  CGPA: %.2f  (%s)%n", cgpa, cgpaClassification(cgpa));
            }
            System.out.println(SEPARATOR);
        } catch (ServiceException e) {
            error(e.getMessage());
        }
    }

    private void deleteMenu() {
        System.out.println("[ DELETE RECORD ]");
        System.out.println("  1. Delete Student");
        System.out.println("  2. Delete Course");
        System.out.println("  3. Delete Grade Entry");
        System.out.println("  0. Back");
        int choice = readInt("Enter choice: ", 0, 3);
        switch (choice) {
            case 1 -> {
                String code = readString("Enter student code to delete: ");
                if (confirm("Delete student '" + code + "' and all their grades? (yes/no): ")) {
                    try { service.deleteStudent(code); success("Student deleted."); }
                    catch (ServiceException e) { error(e.getMessage()); }
                }
            }
            case 2 -> {
                String code = readString("Enter course code to delete: ");
                if (confirm("Delete course '" + code + "' and all related grades? (yes/no): ")) {
                    try { service.deleteCourse(code); success("Course deleted."); }
                    catch (ServiceException e) { error(e.getMessage()); }
                }
            }
            case 3 -> {
                String sc = readString("Enter student code: ");
                String cc = readString("Enter course code : ");
                if (confirm("Delete grade for " + sc + " in " + cc + "? (yes/no): ")) {
                    try { service.deleteGrade(sc, cc); success("Grade deleted."); }
                    catch (ServiceException e) { error(e.getMessage()); }
                }
            }
            case 0 -> {}
        }
    }

    private void showGradingScale() {
        System.out.println("[ GRADING SCALE (4.0 System) ]");
        System.out.println(THIN_SEP);
        System.out.printf("  %-8s %s%n", "Grade", "Points");
        System.out.println(THIN_SEP);
        String[][] scale = {
            {"A / A+", "4.00"}, {"A-", "3.70"}, {"B+", "3.30"},
            {"B",      "3.00"}, {"B-", "2.70"}, {"C+", "2.30"},
            {"C",      "2.00"}, {"C-", "1.70"}, {"D+", "1.30"},
            {"D",      "1.00"}, {"F",  "0.00"}
        };
        for (String[] row : scale) {
            System.out.printf("  %-8s %s%n", row[0], row[1]);
        }
        System.out.println(THIN_SEP);
        System.out.println("  CGPA Classifications:");
        System.out.println("    3.50 – 4.00 : Distinction / Dean's List");
        System.out.println("    3.00 – 3.49 : First Class");
        System.out.println("    2.50 – 2.99 : Second Class Upper");
        System.out.println("    2.00 – 2.49 : Second Class Lower");
        System.out.println("    1.00 – 1.99 : Pass");
        System.out.println("    0.00 – 0.99 : Fail");
    }

    // -------------------------------------------------------
    // Input helpers
    // -------------------------------------------------------

    private String readString(String prompt) {
        String value;
        do {
            System.out.print(prompt);
            value = scanner.nextLine().trim();
            if (value.isEmpty()) System.out.println("  Input cannot be empty. Please try again.");
        } while (value.isEmpty());
        return value;
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
                System.out.println("  Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (val >= min && val <= max) return val;
                System.out.println("  Please enter a value between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Please enter a numeric value.");
            }
        }
    }

    private boolean confirm(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim().equalsIgnoreCase("yes");
    }

    private void pauseForEnter() {
        System.out.print("\nPress ENTER to continue...");
        scanner.nextLine();
    }

    // -------------------------------------------------------
    // Output helpers
    // -------------------------------------------------------

    private void success(String msg) { System.out.println("\n  ✔  " + msg); }
    private void error(String msg)   { System.out.println("\n  ✖  ERROR: " + msg); }

    private String cgpaClassification(double cgpa) {
        if (cgpa >= 3.50) return "Distinction / Dean's List";
        if (cgpa >= 3.00) return "First Class";
        if (cgpa >= 2.50) return "Second Class Upper";
        if (cgpa >= 2.00) return "Second Class Lower";
        if (cgpa >= 1.00) return "Pass";
        return "Fail";
    }
}
