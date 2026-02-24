package com.ems.exception;

/**
 * Exception thrown for business logic violations
 * Examples: insufficient leave balance, overlapping dates
 * Results in HTTP 400 Bad Request response
 */
public class BusinessException extends RuntimeException {
    
    /**
     * Constructor with error message
     * @param message Description of business rule violation
     */
    public BusinessException(String message) {
        super(message);
    }
    
    /**
     * Constructor with message and cause
     * @param message Error message
     * @param cause Root cause exception
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}