package com.booksphere.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Records a student borrowing a book.
 *
 * <p>This is an "associative entity" — it connects {@link Student} and {@link Book}
 * while carrying its own data (dates, status).  A pure @ManyToMany join table
 * cannot hold extra columns; the associative entity pattern solves this.</p>
 *
 * <p>Status lifecycle:
 *   {@code BORROWED} → (return action) → {@code RETURNED}
 *   A scheduled job (not in scope here) could move BORROWED past due-date → {@code OVERDUE}.</p>
 */
@Entity
@Table(name = "borrow_records")
public class BorrowRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Student is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @NotNull(message = "Book is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @NotNull
    @Column(name = "borrow_date", nullable = false)
    private LocalDate borrowDate;

    /** Null until the book is returned. */
    @Column(name = "return_date")
    private LocalDate returnDate;

    /** BORROWED | RETURNED | OVERDUE */
    @Column(nullable = false, length = 20)
    private String status = "BORROWED";

    // ── Getters / Setters ────────────────────────────────────────────────────

    public Long       getId()                          { return id; }
    public void       setId(Long id)                   { this.id = id; }

    public Student    getStudent()                     { return student; }
    public void       setStudent(Student s)            { this.student = s; }

    public Book       getBook()                        { return book; }
    public void       setBook(Book b)                  { this.book = b; }

    public LocalDate  getBorrowDate()                  { return borrowDate; }
    public void       setBorrowDate(LocalDate d)       { this.borrowDate = d; }

    public LocalDate  getReturnDate()                  { return returnDate; }
    public void       setReturnDate(LocalDate d)       { this.returnDate = d; }

    public String     getStatus()                      { return status; }
    public void       setStatus(String status)         { this.status = status; }

    @Transient
    public boolean isReturned() { return "RETURNED".equals(status); }
}
