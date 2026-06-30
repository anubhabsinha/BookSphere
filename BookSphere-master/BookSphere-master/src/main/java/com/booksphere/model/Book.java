package com.booksphere.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.HashSet;
import java.util.Set;

/**
 * A book in the library catalog.
 *
 * <p>Relationships:
 * <ul>
 *   <li>{@code @ManyToOne} to {@link Author} — one author, many books.</li>
 *   <li>{@code @ManyToMany} to {@link Category} — a book can belong to multiple
 *       categories and a category can contain multiple books.</li>
 * </ul>
 * </p>
 *
 * <p>FetchType.LAZY is used on both relationships.  This means Hibernate does NOT
 * load the Author or Categories when the Book is first fetched — it issues
 * additional SQL only when you actually call {@code book.getAuthor()} or
 * {@code book.getCategories()}.  This is the default and is almost always
 * the right choice.  EAGER would load author + all categories on every book
 * query, even when you only need the title.</p>
 */
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    @Column(nullable = false, length = 200)
    private String title;

    @Size(max = 20, message = "ISBN cannot exceed 20 characters")
    @Column(unique = true, length = 20)
    private String isbn;

    @Min(value = 1000, message = "Publish year seems too old")
    @Max(value = 2100, message = "Publish year seems too far in the future")
    private Integer publishYear;

    /**
     * Many books → one author.
     * FetchType.LAZY: author data is loaded only when accessed, avoiding N+1 on book lists.
     * @JoinColumn specifies the FK column name in the books table.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private Author author;

    /**
     * Many books ↔ many categories.
     * @JoinTable creates the junction table:
     *   book_categories(book_id FK → books.id, category_id FK → categories.id)
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "book_categories",
            joinColumns        = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();

    @Min(value = 0, message = "Available copies cannot be negative")
    @Column(nullable = false)
    private int availableCopies = 1;

    @Min(value = 1, message = "Total copies must be at least 1")
    @Column(nullable = false)
    private int totalCopies = 1;

    // ── Getters / Setters ────────────────────────────────────────────────────

    public Long         getId()                          { return id; }
    public void         setId(Long id)                   { this.id = id; }

    public String       getTitle()                       { return title; }
    public void         setTitle(String title)           { this.title = title; }

    public String       getIsbn()                        { return isbn; }
    public void         setIsbn(String isbn)             { this.isbn = isbn; }

    public Integer      getPublishYear()                 { return publishYear; }
    public void         setPublishYear(Integer y)        { this.publishYear = y; }

    public Author       getAuthor()                      { return author; }
    public void         setAuthor(Author author)         { this.author = author; }

    public Set<Category>getCategories()                  { return categories; }
    public void         setCategories(Set<Category> c)   { this.categories = c; }

    public int          getAvailableCopies()             { return availableCopies; }
    public void         setAvailableCopies(int n)        { this.availableCopies = n; }

    public int          getTotalCopies()                 { return totalCopies; }
    public void         setTotalCopies(int n)            { this.totalCopies = n; }

    /** Convenience: is at least one copy available to borrow? */
    @Transient
    public boolean isAvailable() { return availableCopies > 0; }
}
