package com.java.fashionshop.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardized error response for REST API
 * 
 * This class provides a consistent error response format
 * across all API endpoints following REST best practices.
 * 
 * Example JSON response:
 * {
 *   "timestamp": "2026-05-29T10:30:45",
 *   "status": 403,
 *   "error": "FORBIDDEN",
 *   "message": "Bạn không có quyền thao tác với user này",
 *   "path": "/api/admin/users/123",
 *   "errorCode": "FORBIDDEN",
 *   "details": ["Additional error details"]
 * }
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    
    private int status;
    
    private String error;
    
    private String message;
    
    private String path;
    
    private String errorCode;
    
    private List<String> details;
    
    /**
     * Default constructor
     */
    public ErrorResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructor with basic fields
     * 
     * @param status HTTP status code
     * @param error HTTP status reason phrase
     * @param message Error message
     * @param path Request path
     */
    public ErrorResponse(int status, String error, String message, String path) {
        this();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.errorCode = error;
    }
    
    /**
     * Constructor with all fields
     * 
     * @param status HTTP status code
     * @param error HTTP status reason phrase
     * @param message Error message
     * @param path Request path
     * @param errorCode Custom error code
     */
    public ErrorResponse(int status, String error, String message, String path, String errorCode) {
        this();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.errorCode = errorCode;
    }
    
    /**
     * Constructor with details
     * 
     * @param status HTTP status code
     * @param error HTTP status reason phrase
     * @param message Error message
     * @param path Request path
     * @param errorCode Custom error code
     * @param details Additional error details
     */
    public ErrorResponse(int status, String error, String message, String path, String errorCode, List<String> details) {
        this();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.errorCode = errorCode;
        this.details = details;
    }
    
    // ============================================
    // BUILDER PATTERN
    // ============================================
    
    /**
     * Create builder
     * 
     * @return ErrorResponse builder
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * Builder class for ErrorResponse
     */
    public static class Builder {
        private final ErrorResponse response;
        
        public Builder() {
            this.response = new ErrorResponse();
        }
        
        public Builder status(int status) {
            response.status = status;
            return this;
        }
        
        public Builder status(HttpStatus httpStatus) {
            response.status = httpStatus.value();
            response.error = httpStatus.getReasonPhrase();
            response.errorCode = httpStatus.name();
            return this;
        }
        
        public Builder error(String error) {
            response.error = error;
            return this;
        }
        
        public Builder message(String message) {
            response.message = message;
            return this;
        }
        
        public Builder path(String path) {
            response.path = path;
            return this;
        }
        
        public Builder errorCode(String errorCode) {
            response.errorCode = errorCode;
            return this;
        }
        
        public Builder details(List<String> details) {
            response.details = details;
            return this;
        }
        
        public Builder timestamp(LocalDateTime timestamp) {
            response.timestamp = timestamp;
            return this;
        }
        
        public ErrorResponse build() {
            return response;
        }
    }
    
    // ============================================
    // GETTERS AND SETTERS
    // ============================================
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public int getStatus() {
        return status;
    }
    
    public void setStatus(int status) {
        this.status = status;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getPath() {
        return path;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public List<String> getDetails() {
        return details;
    }
    
    public void setDetails(List<String> details) {
        this.details = details;
    }
}
