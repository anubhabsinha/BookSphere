package com.booksphere.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Student entity — core domain object of the Student Management module.
 *
 * <p>Mapping notes:
 * <ul>
 *   <li>The physical naming strategy in AppConfig converts camelCase field names
 *       to snake_case column names automatically — no need to write
 *       {@code @Column(name="first_name")} unless overriding the convention.</li>
 *   <li>{@code LocalDate} maps to MySQL {@code DATE} natively in Hibernate 6
 *       without needing {@code @Temporal}.</li>
 *   <li>{@code BigDecimal} for GPA avoids floating-point precision errors that
 *       {@code double} would introduce (e.g. 3.7 stored as 3.6999999...).</li>
 * </ul>
 * </p>
 */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name cannot exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name cannot exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email address")
    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Size(max = 20, message = "Phone cannot exceed 20 characters")
    @Column(length = 20)
    private String phone;

    @NotNull(message = "Enrollment date is required")
    @PastOrPresent(message = "Enrollment date cannot be in the future")
    private LocalDate enrollmentDate;

    @NotBlank(message = "Department is required")
    @Column(nullable = false, length = 100)
    private String department;

    @NotNull(message = "GPA is required")
    @DecimalMin(value = "0.0", message = "GPA cannot be negative")
    @DecimalMax(value = "4.0", message = "GPA cannot exceed 4.0")
    @Column(precision = 3, scale = 2)
    private BigDecimal gpa;

    // ── Convenience method ────────────────────────────────────────────────────

    /** Returns "John Doe" — useful in templates: {@code ${student.fullName}}. */
    @Transient  // not mapped to a column — computed on the fly
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public Long       getId()                        { return id; }
    public void       setId(Long id)                 { this.id = id; }

    public String     getFirstName()                 { return firstName; }
    public void       setFirstName(String fn)        { this.firstName = fn; }

    public String     getLastName()                  { return lastName; }
    public void       setLastName(String ln)         { this.lastName = ln; }

    public String     getEmail()                     { return email; }
    public void       setEmail(String email)         { this.email = email; }

    public String     getPhone()                     { return phone; }
    public void       setPhone(String phone)         { this.phone = phone; }

    public LocalDate  getEnrollmentDate()            { return enrollmentDate; }
    public void       setEnrollmentDate(LocalDate d) { this.enrollmentDate = d; }

    public String     getDepartment()                { return department; }
    public void       setDepartment(String dept)     { this.department = dept; }

    public BigDecimal getGpa()                       { return gpa; }
    public void       setGpa(BigDecimal gpa)         { this.gpa = gpa; }
}
