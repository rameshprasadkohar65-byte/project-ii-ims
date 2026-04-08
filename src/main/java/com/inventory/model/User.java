package com.inventory.model;

import java.sql.Timestamp;

/**
 * User - Model class for system users
 */
public class User {

    private int userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String role;   // admin | manager | staff
    private Timestamp createdAt;
    private boolean isActive;

    public User() {}

    public User(String username, String password, String fullName, String email, String role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email    = email;
        this.role     = role;
    }

    // Getters and Setters
    public int getUserId()                    { return userId; }
    public void setUserId(int userId)         { this.userId = userId; }

    public String getUsername()               { return username; }
    public void setUsername(String username)  { this.username = username; }

    public String getPassword()               { return password; }
    public void setPassword(String password)  { this.password = password; }

    public String getFullName()               { return fullName; }
    public void setFullName(String fullName)  { this.fullName = fullName; }

    public String getEmail()                  { return email; }
    public void setEmail(String email)        { this.email = email; }

    public String getRole()                   { return role; }
    public void setRole(String role)          { this.role = role; }

    public Timestamp getCreatedAt()           { return createdAt; }
    public void setCreatedAt(Timestamp t)     { this.createdAt = t; }

    public boolean isActive()                 { return isActive; }
    public void setActive(boolean active)     { this.isActive = active; }

    public boolean isAdmin()   { return "admin".equals(this.role); }
    public boolean isManager() { return "manager".equals(this.role); }
}
