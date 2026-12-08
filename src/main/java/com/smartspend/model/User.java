package com.smartspend.model;

import java.sql.Timestamp;

/**
 * User model representing a row in the 'users' table.
 * passwordHash is used only during authentication and never stored in HttpSession.
 */
public class User {

    private int id;
    private String fullName;
    private String email;
    private String passwordHash;
    private Timestamp createdAt;

    public User() {
    }

    public User(int id, String fullName, String email, String passwordHash, Timestamp createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
