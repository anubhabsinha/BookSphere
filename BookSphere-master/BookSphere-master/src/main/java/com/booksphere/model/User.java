package com.booksphere.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Represents an application user (librarian / admin).
 * Passwords are stored as BCrypt hashes — never in plaintext.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be 3–50 characters")
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    /** BCrypt hash — never expose this field in API responses or logs. */
    @NotBlank(message = "Password is required")
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "Full name is required")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /** e.g. ADMIN, LIBRARIAN */
    @Column(nullable = false, length = 20)
    private String role = "LIBRARIAN";

    @Column(nullable = false)
    private boolean active = true;

    // ── Getters / Setters ────────────────────────────────────────────────────

    public Long    getId()                  { return id; }
    public void    setId(Long id)           { this.id = id; }

    public String  getUsername()            { return username; }
    public void    setUsername(String u)    { this.username = u; }

    public String  getPassword()            { return password; }
    public void    setPassword(String p)    { this.password = p; }

    public String  getFullName()            { return fullName; }
    public void    setFullName(String fn)   { this.fullName = fn; }

    public String  getRole()                { return role; }
    public void    setRole(String role)     { this.role = role; }

    public boolean isActive()               { return active; }
    public void    setActive(boolean active){ this.active = active; }
}
