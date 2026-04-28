package com.ecommerce.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection Class
 * Handles MySQL database connection using JDBC DriverManager.
 * Provides a method to get database connection and handle connection errors.
 */
public class DBConnection {
    
    // Database configuration constants
    private static final String DB_URL = "jdbc:mysql://localhost:3306/ecommerce_db";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "Kondreddy@1505";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    /**
     * Get database connection
     * @return Connection object to MySQL database
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        Connection connection = null;
        
        try {
            // Load MySQL JDBC Driver
            Class.forName(DB_DRIVER);
            System.out.println("✓ MySQL JDBC Driver loaded successfully");
            
            // Establish connection
            connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            System.out.println("✓ Database connection established successfully");
            
        } catch (ClassNotFoundException e) {
            System.err.println("✗ MySQL JDBC Driver not found!");
            System.err.println("  Error: " + e.getMessage());
            System.err.println("  Solution: Please add mysql-connector-java JAR to lib folder");
            throw new SQLException("JDBC Driver not found", e);
            
        } catch (SQLException e) {
            System.err.println("✗ Database connection failed!");
            System.err.println("  Error: " + e.getMessage());
            System.err.println("  Please check:");
            System.err.println("  1. MySQL server is running");
            System.err.println("  2. Database 'ecommerce' exists");
            System.err.println("  3. Username and password are correct");
            throw e;
        }
        
        return connection;
    }

    /**
     * Close database connection safely
     * @param connection Connection to be closed
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("✓ Database connection closed");
            } catch (SQLException e) {
                System.err.println("✗ Error closing connection: " + e.getMessage());
            }
        }
    }
}
