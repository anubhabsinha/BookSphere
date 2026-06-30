package com.booksphere.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Catches exceptions thrown by any controller and renders a friendly error page
 * instead of exposing a stack trace to the user.
 *
 * <p>{@code @ControllerAdvice} means "apply the @ExceptionHandler methods inside
 * this class to ALL controllers in the application", not just one.</p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Handles known domain exceptions (e.g. book not available, record not found). */
    @ExceptionHandler(BookSphereException.class)
    public ModelAndView handleBookSphereException(BookSphereException ex, HttpServletRequest request) {
        LOG.warn("BookSphere :: BusinessException on {} — {}", request.getRequestURI(), ex.getMessage());
        return buildErrorView(ex.getMessage(), 400, request.getRequestURI());
    }

    /** Catches any unhandled exception as a last resort. */
    @ExceptionHandler(Exception.class)
    public ModelAndView handleGenericException(Exception ex, HttpServletRequest request) {
        LOG.error("BookSphere :: Unhandled exception on {}", request.getRequestURI(), ex);
        return buildErrorView("An unexpected error occurred. Please try again.", 500, request.getRequestURI());
    }

    private ModelAndView buildErrorView(String message, int statusCode, String path) {
        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("errorMessage", message);
        mav.addObject("statusCode",   statusCode);
        mav.addObject("path",         path);
        mav.addObject("ctx",          "");  // layout requires ${ctx}; interceptor not called for error views
        return mav;
    }
}
