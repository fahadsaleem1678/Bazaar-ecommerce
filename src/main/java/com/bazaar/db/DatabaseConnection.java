package com.bazaar.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection - Implements the Singleton Design Pattern
 * 
 * GoF SINGLETON PATTERN:
 * Ensures that only one instance of the database connection exists throughout
 * the application lifecycle. This prevents resource wastage and ensures
 * consistent database access across all repository classes.
 * 
 * BENEFITS:
 * - Single point of database access
 * - Resource efficiency (one connection pool)
 * - Thread-safe implementation
 * - Lazy initialization
 */
public class DatabaseConnection {
    
    // The single instance (Singleton)
    private static DatabaseConnection instance;
    
    // Database connection object
    private Connection connection;

    private static String envOr(String key, String defaultValue) {
        String v = System.getenv(key);
        return (v != null && !v.isBlank()) ? v : defaultValue;
    }

    // Database configuration (MYSQL_* env vars match Docker Compose service linking)
    private static final String DB_HOST = envOr("MYSQL_HOST", "localhost");
    private static final String DB_PORT = envOr("MYSQL_PORT", "3306");
    private static final String DB_NAME = envOr("MYSQL_DATABASE", "bazaar_db");
    private static final String DB_USER = envOr("MYSQL_USER", "root");
    private static final String DB_PASSWORD = envOr("MYSQL_PASSWORD", "root");
    private static final String DB_URL = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
            + "?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    
    /**
     * Private constructor prevents instantiation from outside the class
     * This is a KEY characteristic of the Singleton pattern
     */
    private DatabaseConnection() {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            this.connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            System.out.println("Database connection established successfully!");
            
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
            throw new RuntimeException("Failed to load database driver", e);
        } catch (SQLException e) {
            System.err.println("Failed to establish database connection: " + e.getMessage());
            throw new RuntimeException("Failed to connect to database", e);
        }
    }
    
    /**
     * Public method to get the single instance (Singleton access point)
     * Thread-safe implementation using synchronized keyword
     * 
     * @return The single DatabaseConnection instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Get the active database connection
     * 
     * @return Active Connection object
     * @throws SQLException if connection is closed or invalid
     */
    public Connection getConnection() throws SQLException {
        // Check if connection is still valid, reconnect if needed
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                // Close old connection if it exists but is invalid
                if (connection != null && !connection.isClosed()) {
            try {
                        connection.close();
                    } catch (SQLException e) {
                        // Ignore errors when closing invalid connection
                    }
                }
                // Create new connection
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("Database connection established/re-established!");
            }
            } catch (SQLException e) {
            // If validation check fails, try to reconnect
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException closeEx) {
                // Ignore errors when closing
            }
            // Create new connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connection re-established after error!");
        }
        return connection;
    }
    
    /**
     * Close the database connection
     * Should be called during application shutdown
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed successfully!");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
    
    /**
     * Test database connectivity
     * 
     * @return true if connection is valid, false otherwise
     */
    public boolean testConnection() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Prevent cloning of the singleton instance
     * 
     * POLYMORPHISM - Method Override:
     * The @Override annotation indicates this method overrides the clone() method
     * from the Object class. This demonstrates polymorphism where we provide a
     * specific implementation that prevents cloning of the singleton instance.
     */
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Singleton instance cannot be cloned");
    }
}

