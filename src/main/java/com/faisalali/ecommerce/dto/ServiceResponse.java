package com.faisalali.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ServiceResponse<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private boolean status;
    private String statusCode;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    // ✅ Factory method for success responses
    public static <T> ServiceResponse<T> success(String statusCode, String message, T data) {
        return ServiceResponse.<T>builder()
                .status(true)
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    // ✅ Factory method for error responses (optional but useful)
    public static <T> ServiceResponse<T> error(String statusCode, String message) {
        return ServiceResponse.<T>builder()
                .status(false)
                .statusCode(statusCode)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ServiceResponse<T> error(String statusCode, String message, T data) {
        return ServiceResponse.<T>builder()
                .status(false)
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
}