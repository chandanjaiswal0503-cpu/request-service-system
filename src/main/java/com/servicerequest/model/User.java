package com.servicerequest.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB Document model for the 'users' collection.
 * Represents both ROLE_USER (Customer) and ROLE_ADMIN accounts.
 */
@Document(collection = "users")
public class User {

    /** MongoDB ObjectId — stored as String for simplicity */
    @Id
    private String id;

    /** Unique login username */
    @Indexed(unique = true)
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    /** BCrypt-hashed password (never stored in plain text) */
    @NotBlank(message = "Password is required")
    private String password;

    /** Unique email address */
    @Indexed(unique = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    /** User's display name */
    private String fullName;

    /** Phone number (optional) */
    private String phone;

    /** Department or organization unit */
    private String department;

    /**
     * Granted authorities — e.g., ["ROLE_USER"] or ["ROLE_ADMIN"].
     * Spring Security reads these for authorization decisions.
     */
    private List<String> roles = new ArrayList<>();

    /** Timestamp of account creation */
    private LocalDateTime createdDate;

    /** Whether this account is currently active */
    private boolean active = true;

    // ==================== Constructors ====================

    public User() {}

    public User(String username, String password, String email, String fullName, List<String> roles) {
        this.username    = username;
        this.password    = password;
        this.email       = email;
        this.fullName    = fullName;
        this.roles       = roles;
        this.createdDate = LocalDateTime.now();
    }

    // ==================== Getters & Setters ====================

    public String getId()                       { return id; }
    public void setId(String id)               { this.id = id; }

    public String getUsername()                 { return username; }
    public void setUsername(String username)   { this.username = username; }

    public String getPassword()                 { return password; }
    public void setPassword(String password)   { this.password = password; }

    public String getEmail()                    { return email; }
    public void setEmail(String email)         { this.email = email; }

    public String getFullName()                 { return fullName; }
    public void setFullName(String fullName)   { this.fullName = fullName; }

    public String getPhone()                    { return phone; }
    public void setPhone(String phone)         { this.phone = phone; }

    public String getDepartment()               { return department; }
    public void setDepartment(String dept)     { this.department = dept; }

    public List<String> getRoles()              { return roles; }
    public void setRoles(List<String> roles)   { this.roles = roles; }

    public LocalDateTime getCreatedDate()       { return createdDate; }
    public void setCreatedDate(LocalDateTime d){ this.createdDate = d; }

    public boolean isActive()                   { return active; }
    public void setActive(boolean active)      { this.active = active; }
}
