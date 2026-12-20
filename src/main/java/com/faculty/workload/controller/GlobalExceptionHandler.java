package com.faculty.workload.controller;

import com.faculty.workload.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Global Spring MVC exception handler rendering styled institutional 404/500 error pages.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final DateTimeFormatter REF_TIME_FMT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmm");

    @ExceptionHandler({
            ResourceNotFoundException.class,
            NoHandlerFoundException.class,
            NoResourceFoundException.class
    })
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(Exception ex, HttpServletRequest request, Model model) {
        log.warn("HTTP 404 for URI={}: {}", request.getRequestURI(), ex.getMessage());
        populateErrorModel(
                model,
                404,
                "NOT_FOUND",
                "Record or Page Not Found",
                ex instanceof ResourceNotFoundException
                        ? ex.getMessage()
                        : "The requested faculty profile, course, or page could not be found or may have been moved.",
                null
        );
        return "error/error";
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleDatabaseError(DataAccessException ex, HttpServletRequest request, Model model) {
        String refId = generateRefId();
        log.error("Database error ref={} on URI={}", refId, request.getRequestURI(), ex);
        populateErrorModel(
                model,
                500,
                "DATABASE_ERROR",
                "Database Operation Failed",
                "A database error occurred while processing your request. No partial changes were committed.",
                refId
        );
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex, HttpServletRequest request, Model model) {
        String refId = generateRefId();
        log.error("Unhandled error ref={} on URI={}", refId, request.getRequestURI(), ex);
        populateErrorModel(
                model,
                500,
                "INTERNAL_ERROR",
                "Unexpected System Error",
                "We encountered an unexpected issue processing your request. No data was modified.",
                refId
        );
        return "error/error";
    }

    private void populateErrorModel(
            Model model,
            int statusCode,
            String errorCode,
            String title,
            String message,
            String refId) {
        model.addAttribute("pageTitle", statusCode + " — " + title);
        model.addAttribute("breadcrumbCurrent", "Error " + statusCode);
        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorCode", errorCode);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessageText", message);
        model.addAttribute("errorRefId", refId);
    }

    private String generateRefId() {
        String suffix = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "ERR-" + LocalDateTime.now().format(REF_TIME_FMT) + "-" + suffix;
    }
}
