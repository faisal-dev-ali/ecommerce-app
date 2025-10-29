package com.faisalali.ecommerce.exception;

import com.faisalali.ecommerce.constant.ErrorCode;
import com.faisalali.ecommerce.dto.ServiceResponse;
import com.faisalali.ecommerce.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 🌍 Global Exception Handler — Flipkart-style
 *
 * ✅ Centralized exception translation
 * ✅ Structured JSON logging
 * ✅ Consistent ErrorCode-driven responses
 * ✅ Sends email alerts for critical 5xx exceptions
 */
@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final EmailService emailService;

    // 🔹 Handle custom business exceptions
    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ServiceResponse<?>> handleBaseException(BaseException ex) {
        log.info("code {}", ex.getErrorCode());
        ErrorCode errorCode = ErrorCode.fromCode(ex.getErrorCode());
        HttpStatus status = errorCode.getHttpStatus();

        log.warn("[{}] {} | at: {}", errorCode.getCode(), ex.getMessage(), LocalDateTime.now());

        ServiceResponse<?> response = ServiceResponse.error(
                errorCode.getCode(),
                ex.getMessage()
        );

        // Optional: send alerts for high-severity errors
        if (status.is5xxServerError()) {
            emailService.sendExceptionAlert(
                    "🚨 [Critical] BaseException Alert: " + errorCode.getCode(),
                    ex
            );
        }

        return ResponseEntity.status(status).body(response);
    }

    // 🔹 Handle validation failures (DTO or @Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ServiceResponse<Map<String, String>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }

        ErrorCode errorCode = ErrorCode.VALIDATION_ERROR;
        log.debug("[{}] Validation failed: {}", errorCode.getCode(), fieldErrors);

        ServiceResponse<Map<String, String>> response = ServiceResponse.error(
                errorCode.getCode(),
                "Validation failed for one or more fields",
                fieldErrors
        );

        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    // 🔹 Handle unexpected or uncaught exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ServiceResponse<?>> handleGeneric(Exception ex) {
        String detailedMessage = "[SYS_500] Unexpected Exception: " + ex.getMessage();
        log.error(detailedMessage, ex);

        emailService.sendExceptionAlert("🚨 E-commerce Application Exception Alert", ex);

        ServiceResponse<?> apiResponse = ServiceResponse.error(
                ErrorCode.SERVER_ERROR.getCode(),
                detailedMessage // ✅ Include real cause instead of generic message
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // 🔹 (Optional) Handle specific common system-level exceptions
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ServiceResponse<?>> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;

        log.warn("[{}] Bad input: {}", errorCode.getCode(), ex.getMessage());

        ServiceResponse<?> response = ServiceResponse.error(
                errorCode.getCode(),
                ex.getMessage()
        );

        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ServiceResponse<?>> handleInvalidRequest(InvalidRequestException ex) {
        ServiceResponse<?> response = ServiceResponse.error(ErrorCode.VALIDATION_ERROR.getCode(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ServiceResponse<?>> handleDuplicate(DataIntegrityViolationException ex) {
        ServiceResponse<?> response = ServiceResponse.error(ErrorCode.DUPLICATE.getCode(), "Duplicate record");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ServiceResponse<?>> handleDuplicateResourceException(DuplicateResourceException ex) {
        ServiceResponse<?> response = ServiceResponse.error(ErrorCode.DUPLICATE.getCode(), ErrorCode.DUPLICATE.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ServiceResponse<?>> handleResourceNotFoundException(ResourceNotFoundException e) {
        ServiceResponse<?> response = ServiceResponse.error(ErrorCode.USER_NOT_FOUND.getCode(), ErrorCode.NOT_FOUND.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ServiceResponse<?>> handleInvalidCredentialsException(InvalidCredentialsException ex) {
        ServiceResponse<?> response = ServiceResponse.error(ErrorCode.INVALID_REQUEST.getCode(), ErrorCode.INVALID_REQUEST.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ServiceResponse<?>> invalidTokenException(InvalidTokenException ex) {
        ServiceResponse<?> response = ServiceResponse.error(ex.getErrorCode(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }


}
