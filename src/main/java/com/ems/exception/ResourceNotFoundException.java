package com.ems.exception;

/**
 * Exception thrown when a requested resource is not found
 * Results in HTTP 404 Not Found response
 */
public class ResourceNotFoundException extends RuntimeException {
    
    /**
     * Constructor with error message
     * @param message Description of what resource was not found
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructor with message and cause
     * @param message Error message
     * @param cause Root cause exception
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}