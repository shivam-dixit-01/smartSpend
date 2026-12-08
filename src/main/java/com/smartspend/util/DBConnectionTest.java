package com.smartspend.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Simple CLI utility to verify MySQL connectivity without printing credentials.
 */
public class DBConnectionTest {

    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT 1");
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                System.out.println("SUCCESS: Connected to MySQL database 'smartspend'.");
            }
        } catch (SQLException e) {
            System.err.println("FAILED: Could not connect to MySQL.");
            System.err.println("Diagnosis: " + diagnoseError(e));
        }
    }

    private static String diagnoseError(SQLException e) {
        String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
        String sqlState = e.getSQLState() != null ? e.getSQLState() : "";

        if (msg.contains("driver not found")) {
            return "MySQL Connector/J driver is missing from classpath.";
        }
        if (msg.contains("configuration is missing")) {
            return "Create src/main/resources/db.properties (from db.properties.example) or set SMARTSPEND_DB_* env vars.";
        }
        if ("08S01".equals(sqlState) || msg.contains("communications link failure")) {
            return "MySQL server may not be running or port 3306 is unreachable.";
        }
        if ("42000".equals(sqlState) || msg.contains("unknown database")) {
            return "Database 'smartspend' does not exist yet. Run database/schema.sql first.";
        }
        if ("28000".equals(sqlState) || msg.contains("access denied")) {
            return "Invalid MySQL username or password in local configuration.";
        }
        return "SQLState=" + sqlState + " (check MySQL server status and database configuration).";
    }
}
