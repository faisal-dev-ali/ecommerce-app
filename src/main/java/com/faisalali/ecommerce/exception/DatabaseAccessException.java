package com.faisalali.ecommerce.exception;

public class DatabaseAccessException extends BaseException {
    public DatabaseAccessException(String message, Throwable cause) {
        super(message, "E503", cause);
    }
}
