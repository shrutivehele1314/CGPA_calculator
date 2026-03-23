package com.cgpa.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the JDBC connection to the MySQL database.
 * Uses a singleton pattern to provide a single shared connection.
 */
public class DatabaseConnection {

    // ---------------------------------------------------------------
    // CONFIGURATION — update these values to match your MySQL setup
    // ---------------------------------------------------------------
    private static final String DB_URL      = "jdbc:mysql://localhost:3306/cgpa_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER     = "root";
    private static final String DB_PASSWORD = "shivaay@7752"; // change this
    // ---------------------------------------------------------------

    private static Connection connection = null;

    /** Returns the single shared {@link Connection}, opening it if necessary. */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("[DB] Connected to MySQL successfully.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found. "
                        + "Ensure mysql-connector-java.jar is in the classpath.", e);
            }
        }
        return connection;
    }

    /** Closes the shared connection if it is open. */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Connection closed.");
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }
}
