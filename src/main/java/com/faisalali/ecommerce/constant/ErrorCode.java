package com.faisalali.ecommerce.constant;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Centralized, structured error code definitions.
 *
 * ✅ Pattern: <MODULE>_<CODE> (e.g., PROD_404)
 * ✅ Includes HTTP status mapping and human-readable messages
 * ✅ Used in exception handling, logging, and API responses
 */
@Getter
public enum ErrorCode {

    // 🔹 Generic Success
    SUCCESS("GEN_200", "Operation successful", HttpStatus.OK),
    CREATED("GEN_201", "Resource created successfully", HttpStatus.CREATED),

    // 🔹 Validation & Request Errors
    VALIDATION_ERROR("REQ_400", "Validation failed", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST("REQ_422", "Invalid request data", HttpStatus.UNPROCESSABLE_ENTITY),

    // 🔹 Authentication & Authorization
    UNAUTHORIZED("AUTH_401", "Unauthorized access", HttpStatus.UNAUTHORIZED),
    FORBIDDEN("AUTH_403", "Forbidden", HttpStatus.FORBIDDEN),

    // 🔹 Resource Handling
    NOT_FOUND("RES_404", "Resource not found", HttpStatus.NOT_FOUND),
    DUPLICATE("RES_409", "Duplicate record found", HttpStatus.CONFLICT),

    // 🔹 Product-Specific Errors
    PRODUCT_NOT_FOUND("PROD_404", "Product not found", HttpStatus.NOT_FOUND),
    USER_NOT_FOUND("USER_4004", "User not found", HttpStatus.NOT_FOUND),
    PRODUCT_EXISTS("PROD_409", "Product already exists", HttpStatus.CONFLICT),

    // 🔹 Server & Database Errors
    DATABASE_ERROR("DB_500", "Database error occurred", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVER_ERROR("SYS_500", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public static ErrorCode fromCode(String code) {
        for (ErrorCode ec : values()) {
            if (ec.code.equalsIgnoreCase(code)) {
                return ec;
            }
        }
        return SERVER_ERROR;
    }

    public static String messageByCode(String code) {
        return fromCode(code).getMessage();
    }
}
