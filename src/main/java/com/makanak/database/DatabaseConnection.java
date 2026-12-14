package com.makanak.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC connection helper for the team's shared MySQL database.
 *
 * Credentials are read from {@code database.properties} on the classpath.
 * Copy {@code database.properties.example} and fill in the values the
 * database teammate provides. Do not put passwords in Java source.
 *
 * Connection is not opened until {@link #getConnection()} is called.
 */
public final class DatabaseConnection {

    private static final String PROPERTIES_FILE = "/database.properties";

    private DatabaseConnection() {
        // Utility class.
    }

    public static boolean isConfigured() {
        try (InputStream input = DatabaseConnection.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                return false;
            }
            Properties properties = new Properties();
            properties.load(input);
            String user = properties.getProperty("db.user", "");
            String password = properties.getProperty("db.password", "");
            return !user.isBlank() && !user.contains("REPLACE_ME") && !password.contains("REPLACE_ME");
        } catch (IOException exception) {
            return false;
        }
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = loadProperties();
        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.user");
        String password = properties.getProperty("db.password");
        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadProperties() throws SQLException {
        try (InputStream input = DatabaseConnection.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new SQLException(
                        "database.properties was not found. Copy database.properties.example and add the shared MySQL details.");
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new SQLException("Could not read database.properties", exception);
        }
    }
}
