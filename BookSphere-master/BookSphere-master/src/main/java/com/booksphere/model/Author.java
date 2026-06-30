package com.booksphere.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** An author who has written one or more books in the catalog. */
@Entity
@Table(name = "authors")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Author name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @Size(max = 2000, message = "Biography cannot exceed 2000 characters")
    @Column(columnDefinition = "TEXT")
    private String biography;

    // ── Getters / Setters ────────────────────────────────────────────────────

    public Long   getId()                  { return id; }
    public void   setId(Long id)           { this.id = id; }

    public String getName()                { return name; }
    public void   setName(String name)     { this.name = name; }

    public String getBiography()           { return biography; }
    public void   setBiography(String bio) { this.biography = bio; }
}
