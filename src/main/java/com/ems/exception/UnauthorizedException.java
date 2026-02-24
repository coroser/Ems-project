package com.ems.exception;

/**
 * Exception thrown for unauthorized access attempts
 * Results in HTTP 401 Unauthorized response
 */
public class UnauthorizedException extends RuntimeException {
    
    /**
     * Constructor with error message
     * @param message Description of authorization failure
     */
    public UnauthorizedException(String message) {
        super(message);
    }
    
    /**
     * Constructor with message and cause
     * @param message Error message
     * @param cause Root cause exception
     */
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}