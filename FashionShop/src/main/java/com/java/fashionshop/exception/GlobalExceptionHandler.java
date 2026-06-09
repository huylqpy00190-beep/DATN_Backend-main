package com.java.fashionshop.exception;

import com.java.fashionshop.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Global exception handler for REST API
 * 
 * This class handles all exceptions thrown by the application
 * and returns standardized error responses to clients.
 * 
 * Handles:
 * - ApiException (custom business logic exceptions)
 * - Spring Security exceptions
 * - Validation exceptions
 * - Generic exceptions
 * 
 * @author Kiro AI Assistant
 * @version 1.0
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * Handle custom ApiException
     * 
     * @param ex ApiException
     * @param request HTTP request
     * @return Error response with appropriate status code
     */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(
            ApiException ex,
            HttpServletRequest request) {
        
        logger.warn("ApiException: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ex.getStatus())
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .errorCode(ex.getErrorCode())
                .build();
        
        return new ResponseEntity<>(errorResponse, ex.getStatus());
    }
    
    /**
     * Handle Spring Security AuthenticationException
     * 
     * @param ex AuthenticationException
     * @param request HTTP request
     * @return 401 Unauthorized error response
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {
        
        logger.warn("AuthenticationException: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        String message = "Xác thực thất bại";
        if (ex instanceof BadCredentialsException) {
            message = "Email hoặc mật khẩu không đúng";
        }
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.UNAUTHORIZED)
                .message(message)
                .path(request.getRequestURI())
                .errorCode("AUTHENTICATION_FAILED")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }
    
    /**
     * Handle Spring Security AccessDeniedException
     * 
     * @param ex AccessDeniedException
     * @param request HTTP request
     * @return 403 Forbidden error response
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex,
            HttpServletRequest request) {
        
        logger.warn("AccessDeniedException: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.FORBIDDEN)
                .message("Bạn không có quyền truy cập tài nguyên này")
                .path(request.getRequestURI())
                .errorCode("ACCESS_DENIED")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.FORBIDDEN);
    }
    
    /**
     * Handle validation errors from @Valid annotation
     * 
     * @param ex MethodArgumentNotValidException
     * @param request HTTP request
     * @return 400 Bad Request with validation error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        
        logger.warn("ValidationException: {} errors - Path: {}", 
                ex.getBindingResult().getErrorCount(), request.getRequestURI());
        
        List<String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST)
                .message("Dữ liệu không hợp lệ")
                .path(request.getRequestURI())
                .errorCode("VALIDATION_FAILED")
                .details(details)
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle HTTP message not readable exception
     * (e.g., malformed JSON)
     * 
     * @param ex HttpMessageNotReadableException
     * @param request HTTP request
     * @return 400 Bad Request error response
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        
        logger.warn("HttpMessageNotReadableException: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST)
                .message("Dữ liệu JSON không hợp lệ")
                .path(request.getRequestURI())
                .errorCode("MALFORMED_JSON")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle method argument type mismatch
     * (e.g., passing string where integer is expected)
     * 
     * @param ex MethodArgumentTypeMismatchException
     * @param request HTTP request
     * @return 400 Bad Request error response
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {
        
        logger.warn("MethodArgumentTypeMismatchException: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        String message = String.format("Tham số '%s' không hợp lệ. Giá trị '%s' không đúng định dạng", 
                ex.getName(), ex.getValue());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST)
                .message(message)
                .path(request.getRequestURI())
                .errorCode("INVALID_PARAMETER")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle no handler found exception (404)
     * 
     * @param ex NoHandlerFoundException
     * @param request HTTP request
     * @return 404 Not Found error response
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandlerFoundException(
            NoHandlerFoundException ex,
            HttpServletRequest request) {
        
        logger.warn("NoHandlerFoundException: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND)
                .message("Không tìm thấy endpoint: " + ex.getRequestURL())
                .path(request.getRequestURI())
                .errorCode("ENDPOINT_NOT_FOUND")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handle IllegalArgumentException
     * 
     * @param ex IllegalArgumentException
     * @param request HTTP request
     * @return 400 Bad Request error response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex,
            HttpServletRequest request) {
        
        logger.warn("IllegalArgumentException: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST)
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .errorCode("ILLEGAL_ARGUMENT")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle IllegalStateException
     * 
     * @param ex IllegalStateException
     * @param request HTTP request
     * @return 400 Bad Request error response
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(
            IllegalStateException ex,
            HttpServletRequest request) {
        
        logger.warn("IllegalStateException: {} - Path: {}", ex.getMessage(), request.getRequestURI());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST)
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .errorCode("ILLEGAL_STATE")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handle NullPointerException
     * 
     * @param ex NullPointerException
     * @param request HTTP request
     * @return 500 Internal Server Error response
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ErrorResponse> handleNullPointerException(
            NullPointerException ex,
            HttpServletRequest request) {
        
        logger.error("NullPointerException: {} - Path: {}", ex.getMessage(), request.getRequestURI(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .message("Lỗi hệ thống: Dữ liệu không tồn tại")
                .path(request.getRequestURI())
                .errorCode("NULL_POINTER")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Handle all other exceptions
     * 
     * @param ex Exception
     * @param request HTTP request
     * @return 500 Internal Server Error response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex,
            HttpServletRequest request) {
        
        logger.error("Unhandled exception: {} - Path: {}", ex.getMessage(), request.getRequestURI(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .message("Đã xảy ra lỗi hệ thống. Vui lòng thử lại sau")
                .path(request.getRequestURI())
                .errorCode("INTERNAL_SERVER_ERROR")
                .build();
        
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
