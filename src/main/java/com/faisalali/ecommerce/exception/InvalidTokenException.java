package com.faisalali.ecommerce.exception;

import lombok.Getter;

@Getter
public class InvalidTokenException extends RuntimeException {
    private final String errorCode;
    public InvalidTokenException(String message) {
        super(message);
        this.errorCode = "E401";
    }
}
