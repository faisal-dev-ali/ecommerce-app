package com.faisalali.ecommerce.exception;

public class InvalidRequestException extends BaseException {
    public InvalidRequestException(String message) {
        super(message, "E400");
    }
    public InvalidRequestException(String message, Throwable cause) {
        super(message, "E400", cause);
    }
}
