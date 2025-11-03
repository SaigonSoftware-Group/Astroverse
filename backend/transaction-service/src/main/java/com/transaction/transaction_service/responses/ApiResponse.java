package com.transaction.transaction_service.responses;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private int status;
    private String message;
    private String responseCode;
    private LocalDateTime timestamp;
    private String path;
    private T payload;

    // Success response factories
    public static <T> ApiResponse<T> success(String message, T payload, String path) {
        return ApiResponse.<T>builder()
                .status(200)
                .message(message)
                .responseCode("SUCCESS")
                .timestamp(LocalDateTime.now())
                .path(path)
                .payload(payload)
                .build();
    }

    public static <T> ApiResponse<T> created(String message, T payload, String path) {
        return ApiResponse.<T>builder()
                .status(201)
                .message(message)
                .responseCode("CREATED")
                .timestamp(LocalDateTime.now())
                .path(path)
                .payload(payload)
                .build();
    }

    public static <T> ApiResponse<T> no_content(String message, String path) {
        return ApiResponse.<T>builder()
                .status(204)
                .message(message)
                .responseCode("NO_CONTENT")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }

    // Error response factories
    public static <T> ApiResponse<T> badRequest(String message, String path) {
        return ApiResponse.<T>builder()
                .status(400)
                .message(message)
                .responseCode("BAD_REQUEST")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> unauthorized(String message, String path) {
        return ApiResponse.<T>builder()
                .status(401)
                .message(message)
                .responseCode("UNAUTHORIZED")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> forbidden(String message, String path) {
        return ApiResponse.<T>builder()
                .status(403)
                .message(message)
                .responseCode("FORBIDDEN")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> notFound(String message, String path) {
        return ApiResponse.<T>builder()
                .status(404)
                .message(message)
                .responseCode("NOT_FOUND")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> conflict(String message, String path) {
        return ApiResponse.<T>builder()
                .status(409)
                .message(message)
                .responseCode("CONFLICT")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> validationError(String message, String path) {
        return ApiResponse.<T>builder()
                .status(422)
                .message(message)
                .responseCode("VALIDATION_ERROR")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> error(String message, String path) {
        return ApiResponse.<T>builder()
                .status(500)
                .message(message)
                .responseCode("INTERNAL_ERROR")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }

    public static <T> ApiResponse<T> serviceUnavailable(String message, String path) {
        return ApiResponse.<T>builder()
                .status(503)
                .message(message)
                .responseCode("SERVICE_UNAVAILABLE")
                .timestamp(LocalDateTime.now())
                .path(path)
                .build();
    }
}
