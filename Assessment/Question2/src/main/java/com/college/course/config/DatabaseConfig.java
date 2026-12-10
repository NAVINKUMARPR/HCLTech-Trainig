package com.college.course.config;

import org.h2.tools.RunScript;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConfig {

    private static final String JDBC_URL = "jdbc:h2:mem:course_db;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
    }

    public static void initializeDatabase(Connection connection) throws SQLException {
        executeScript(connection, "01_schema.sql");
        executeScript(connection, "02_data.sql");
    }

    private static void executeScript(Connection connection, String resourceName) throws SQLException {
        InputStream stream = DatabaseConfig.class.getClassLoader().getResourceAsStream(resourceName);
        if (stream == null) {
            throw new IllegalStateException("SQL script not found on classpath: " + resourceName);
        }
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            RunScript.execute(connection, reader);
        } catch (Exception ex) {
            throw new SQLException("Failed to execute script: " + resourceName, ex);
        }
    }
}
