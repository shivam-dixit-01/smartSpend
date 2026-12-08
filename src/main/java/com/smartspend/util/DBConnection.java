package com.smartspend.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Reusable JDBC connection utility for MySQL 8.x.
 * Reads configuration from environment variables first, then classpath db.properties.
 */
public final class DBConnection {

    private static final String ENV_URL = "SMARTSPEND_DB_URL";
    private static final String ENV_USER = "SMARTSPEND_DB_USER";
    private static final String ENV_PASSWORD = "SMARTSPEND_DB_PASSWORD";
    private static final String PROPERTIES_FILE = "db.properties";

    private DBConnection() {
        // Utility class
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found on classpath.", e);
        }

        Properties config = loadConfig();
        String url = config.getProperty("db.url");
        String user = config.getProperty("db.user");
        String password = config.getProperty("db.password");

        if (isBlank(url) || isBlank(user) || password == null) {
            throw new SQLException(
                "Database configuration is missing. Configure db.properties or SMARTSPEND_DB_* environment variables."
            );
        }

        return DriverManager.getConnection(url.trim(), user.trim(), password);
    }

    private static Properties loadConfig() throws SQLException {
        Properties props = new Properties();

        // 1. Load optional private db.properties from classpath
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input != null) {
                props.load(input);
            }
        } catch (IOException e) {
            throw new SQLException("Unable to read database configuration file.", e);
        }

        // 2. Environment variables override file values when provided
        String envUrl = System.getenv(ENV_URL);
        String envUser = System.getenv(ENV_USER);
        String envPass = System.getenv(ENV_PASSWORD);

        if (!isBlank(envUrl)) {
            props.setProperty("db.url", envUrl);
        }
        if (!isBlank(envUser)) {
            props.setProperty("db.user", envUser);
        }
        if (envPass != null) {
            props.setProperty("db.password", envPass);
        }

        return props;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
