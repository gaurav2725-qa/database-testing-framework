package com.db.automation.connection;

import com.db.automation.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseManager {

    private static final Logger logger =
            LoggerFactory.getLogger(DatabaseManager.class);

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        initConnection();
        runSchemaScript();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void initConnection() {
        try {
            String url      = ConfigManager.getInstance().get("db.url");
            String driver   = ConfigManager.getInstance().get("db.driver");
            String username = ConfigManager.getInstance().getRequired("db.username");
            String password = ConfigManager.getInstance().get("db.password");

            Class.forName(driver);
            connection = DriverManager.getConnection(
                    url, username, password == null ? "" : password);
            logger.info("Database connection established successfully");

        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Database driver not found", e);
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Database connection failed: " + e.getMessage(), e);
        }
    }

    private void runSchemaScript() {
        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream("sql/schema.sql")) {

            if (input == null) {
                throw new RuntimeException("schema.sql not found");
            }

            String sql = new BufferedReader(
                    new InputStreamReader(input))
                    .lines()
                    .collect(Collectors.joining("\n"));

            try (Statement stmt = connection.createStatement()) {
                for (String statement : sql.split(";")) {
                    String trimmed = statement.trim();
                    if (!trimmed.isEmpty()
                            && !trimmed.startsWith("--")) {
                        stmt.execute(trimmed);
                    }
                }
            }

            logger.info("Schema and seed data loaded successfully");

        } catch (IOException | SQLException e) {
            throw new RuntimeException(
                    "Failed to run schema script: "
                            + e.getMessage(), e);
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("Database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing connection: {}",
                    e.getMessage());
        }
    }
}