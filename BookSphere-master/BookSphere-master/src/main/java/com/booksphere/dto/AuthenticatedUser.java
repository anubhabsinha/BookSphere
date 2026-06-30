package com.booksphere.dto;

import java.io.Serial;
import java.io.Serializable;

/**
 * Lightweight, serializable snapshot of a logged-in user stored in HttpSession.
 *
 * <p>We NEVER store the Hibernate {@code User} entity directly in the session
 * because:
 * <ol>
 *   <li>Hibernate entities may carry lazy-loaded collections.  Outside an open
 *       session those proxies cannot be traversed — serialising them throws
 *       {@code LazyInitializationException}.</li>
 *   <li>Sessions are serialised to disk on Tomcat restart / clustering.
 *       Hibernate entities implement no reliable serialisation contract.</li>
 * </ol>
 * This DTO contains only the primitive fields we actually need in templates
 * and interceptors.  It is 100% POJO and trivially serialisable.</p>
 */
public class AuthenticatedUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long   id;
    private String username;
    private String fullName;
    private String role;

    public AuthenticatedUser() {}

    public AuthenticatedUser(Long id, String username, String fullName, String role) {
        this.id       = id;
        this.username = username;
        this.fullName = fullName;
        this.role     = role;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public Long   getId()       { return id; }
    public void   setId(Long id){ this.id = id; }

    public String getUsername()           { return username; }
    public void   setUsername(String u)   { this.username = u; }

    public String getFullName()           { return fullName; }
    public void   setFullName(String fn)  { this.fullName = fn; }

    public String getRole()               { return role; }
    public void   setRole(String role)    { this.role = role; }

    @Override
    public String toString() {
        return "AuthenticatedUser{id=" + id + ", username='" + username + "', role='" + role + "'}";
    }
}
