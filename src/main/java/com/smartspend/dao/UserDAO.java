package com.smartspend.dao;

import com.smartspend.model.User;
import com.smartspend.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object (DAO) for user registration and login queries.
 * Uses PreparedStatement and try-with-resources for safe JDBC operations.
 */
public class UserDAO {

    private static final String SQL_FIND_BY_EMAIL =
        "SELECT id, full_name, email, password_hash, created_at FROM users WHERE email = ? LIMIT 1";

    private static final String SQL_EMAIL_EXISTS =
        "SELECT 1 FROM users WHERE email = ? LIMIT 1";

    private static final String SQL_INSERT_USER =
        "INSERT INTO users (full_name, email, password_hash) VALUES (?, ?, ?)";

    public User findByEmail(String email) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(
                    rs.getInt("id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("password_hash"),
                    rs.getTimestamp("created_at")
                );
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_EMAIL_EXISTS)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean createUser(String fullName, String email, String passwordHash) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT_USER)) {

            stmt.setString(1, fullName);
            stmt.setString(2, email);
            stmt.setString(3, passwordHash);

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected == 1;
        }
    }
}
