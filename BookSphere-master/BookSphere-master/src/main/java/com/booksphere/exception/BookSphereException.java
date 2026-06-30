package com.booksphere.exception;

/** Domain-level exception for BookSphere business rule violations. */
public class BookSphereException extends RuntimeException {
    public BookSphereException(String message)                  { super(message); }
    public BookSphereException(String message, Throwable cause) { super(message, cause); }
}
