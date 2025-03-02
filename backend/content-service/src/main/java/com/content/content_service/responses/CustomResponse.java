package com.content.content_service.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomResponse<T> {
    private int status;
    private String message;
    private T payload;
    private LocalDateTime timestamp;

    public static <T> CustomResponse<T> success(String message, T data) {
        return CustomResponse.<T>builder()
                .status(200)
                .message(message)
                .payload(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> CustomResponse<T> validationError(String message) {
        return CustomResponse.<T>builder()
                .status(201)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> CustomResponse<T> internalError(String message) {
        return CustomResponse.<T>builder()
                .status(500)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> CustomResponse<T> empty(String message) {
        return CustomResponse.<T>builder()
                .status(204)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
}