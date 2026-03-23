package com.cgpa;

import com.cgpa.dao.DatabaseConnection;
import com.cgpa.ui.ConsoleUI;

import java.sql.SQLException;

/**
 * Application entry point.
 * Verifies the database connection before launching the UI.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Starting CGPA Calculator...");
        // Eagerly test the connection so failures are reported up-front
        try {
            DatabaseConnection.getConnection();
        } catch (SQLException e) {
            System.err.println("FATAL: Cannot connect to the database.");
            System.err.println("  " + e.getMessage());
            System.err.println("\nTroubleshooting tips:");
            System.err.println("  1. Ensure MySQL is running.");
            System.err.println("  2. Update DB_URL, DB_USER, DB_PASSWORD in DatabaseConnection.java.");
            System.err.println("  3. Run sql/schema.sql to create the 'cgpa_db' database and tables.");
            System.err.println("  4. Ensure mysql-connector-java.jar is on the classpath (lib/ folder).");
            System.exit(1);
        }

        ConsoleUI ui = new ConsoleUI();
        ui.start();
    }
}
