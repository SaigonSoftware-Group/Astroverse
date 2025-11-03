package com.account.account_service.exceptions;

import com.account.account_service.exceptions.business.AuthenticationException;
import com.account.account_service.exceptions.business.DuplicateResourceException;
import com.account.account_service.exceptions.business.MalformedActionException;
import com.account.account_service.exceptions.business.ResourceNotFoundException;
import com.account.account_service.exceptions.business.ValidationException;
import com.account.account_service.exceptions.technical.DatabaseException;
import com.account.account_service.exceptions.technical.ExternalServiceException;
import com.account.account_service.responses.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiResponse<Object>> handleResourceNotFoundException(
                        ResourceNotFoundException ex, ServletWebRequest request) {
                LOGGER.error("Resource not found: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(ApiResponse.notFound(ex.getMessage(), request.getRequest().getRequestURI()));
        }

        @ExceptionHandler(DuplicateResourceException.class)
        public ResponseEntity<ApiResponse<Object>> handleDuplicateResourceException(
                        DuplicateResourceException ex, ServletWebRequest request) {
                LOGGER.error("Duplicate resource: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(ApiResponse.conflict(ex.getMessage(), request.getRequest().getRequestURI()));
        }

        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ApiResponse<Object>> handleAuthenticationException(
                        Exception ex, ServletWebRequest request) {
                LOGGER.error("Authentication failed", ex);
                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(ApiResponse.error("Authentication failed",
                                                request.getRequest().getRequestURI()));
        }

        @ExceptionHandler(ValidationException.class)
        public ResponseEntity<ApiResponse<Object>> handleValidationException(
                        ValidationException ex, ServletWebRequest request) {
                LOGGER.error("Validation error: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                                .body(ApiResponse.validationError(ex.getMessage(),
                                                request.getRequest().getRequestURI()));
        }

        @ExceptionHandler(DatabaseException.class)
        public ResponseEntity<ApiResponse<Object>> handleDatabaseException(
                        DatabaseException ex, ServletWebRequest request) {
                LOGGER.error("Database error: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error(ex.getMessage(), request.getRequest().getRequestURI()));
        }

        @ExceptionHandler(MalformedActionException.class)
        public ResponseEntity<ApiResponse<Object>> handleMalformedActionException(
                        MalformedActionException ex, ServletWebRequest request) {
                LOGGER.error("Malformed action error: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(ApiResponse.error(ex.getMessage(), request.getRequest().getRequestURI()));
        }

        @ExceptionHandler(ExternalServiceException.class)
        public ResponseEntity<ApiResponse<Object>> handleExternalServiceException(
                        ExternalServiceException ex, ServletWebRequest request) {
                LOGGER.error("External service error: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error(ex.getMessage(), request.getRequest().getRequestURI()));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Object>> handleGlobalException(
                        Exception ex, ServletWebRequest request) {
                LOGGER.error("Unexpected error", ex);
                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(ApiResponse.error("An unexpected error occurred",
                                                request.getRequest().getRequestURI()));
        }

}