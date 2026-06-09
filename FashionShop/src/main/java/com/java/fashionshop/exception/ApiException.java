package com.java.fashionshop.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom API Exception for handling business logic errors
 * 
 * This exception is thrown when business rules are violated
 * and will be caught by GlobalExceptionHandler to return
 * a standardized error response to the client.
 * 
 * Supports multiple constructor patterns for flexibility:
 * - ApiException(String message, HttpStatus status)
 * - ApiException(HttpStatus status, String message)
 * - Factory methods for common HTTP status codes
 * 
 * @author Kiro AI Assistant
 * @version 2.0
 */
public class ApiException extends RuntimeException {
    
    private final HttpStatus status;
    private final String errorCode;
    
    // ============================================
    // CONSTRUCTORS - STANDARD PATTERN (message, status)
    // ============================================
    
    /**
     * Constructor with message and HTTP status
     * RECOMMENDED: Use this pattern for consistency
     * 
     * @param message Error message
     * @param status HTTP status code
     */
    public ApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
        this.errorCode = status.name();
    }
    
    /**
     * Constructor with message, HTTP status, and custom error code
     * 
     * @param message Error message
     * @param status HTTP status code
     * @param errorCode Custom error code
     */
    public ApiException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor with message, HTTP status, and cause
     * 
     * @param message Error message
     * @param status HTTP status code
     * @param cause Root cause exception
     */
    public ApiException(String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = status.name();
    }
    
    /**
     * Constructor with message, HTTP status, error code, and cause
     * 
     * @param message Error message
     * @param status HTTP status code
     * @param errorCode Custom error code
     * @param cause Root cause exception
     */
    public ApiException(String message, HttpStatus status, String errorCode, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = errorCode;
    }
    
    // ============================================
    // CONSTRUCTORS - ALTERNATIVE PATTERN (status, message)
    // ============================================
    
    /**
     * Constructor with HTTP status and message (alternative order)
     * Supports legacy code pattern: new ApiException(HttpStatus.BAD_REQUEST, "message")
     * 
     * @param status HTTP status code
     * @param message Error message
     */
    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
        this.errorCode = status.name();
    }
    
    /**
     * Constructor with HTTP status, message, and custom error code
     * 
     * @param status HTTP status code
     * @param message Error message
     * @param errorCode Custom error code
     */
    public ApiException(HttpStatus status, String message, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor with HTTP status, message, and cause
     * 
     * @param status HTTP status code
     * @param message Error message
     * @param cause Root cause exception
     */
    public ApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
        this.errorCode = status.name();
    }
    
    /**
     * Get HTTP status
     * 
     * @return HTTP status code
     */
    public HttpStatus getStatus() {
        return status;
    }
    
    /**
     * Get error code
     * 
     * @return Error code
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    // ============================================
    // FACTORY METHODS FOR COMMON ERRORS
    // ============================================
    
    /**
     * Create unauthorized exception (401)
     * 
     * @param message Error message
     * @return ApiException with 401 status
     */
    public static ApiException unauthorized(String message) {
        return new ApiException(message, HttpStatus.UNAUTHORIZED);
    }
    
    /**
     * Create forbidden exception (403)
     * 
     * @param message Error message
     * @return ApiException with 403 status
     */
    public static ApiException forbidden(String message) {
        return new ApiException(message, HttpStatus.FORBIDDEN);
    }
    
    /**
     * Create not found exception (404)
     * 
     * @param message Error message
     * @return ApiException with 404 status
     */
    public static ApiException notFound(String message) {
        return new ApiException(message, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Create bad request exception (400)
     * 
     * @param message Error message
     * @return ApiException with 400 status
     */
    public static ApiException badRequest(String message) {
        return new ApiException(message, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Create conflict exception (409)
     * 
     * @param message Error message
     * @return ApiException with 409 status
     */
    public static ApiException conflict(String message) {
        return new ApiException(message, HttpStatus.CONFLICT);
    }
    
    /**
     * Create internal server error exception (500)
     * 
     * @param message Error message
     * @return ApiException with 500 status
     */
    public static ApiException internalServerError(String message) {
        return new ApiException(message, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Create internal server error exception with cause (500)
     * 
     * @param message Error message
     * @param cause Root cause exception
     * @return ApiException with 500 status
     */
    public static ApiException internalServerError(String message, Throwable cause) {
        return new ApiException(message, HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }
}
