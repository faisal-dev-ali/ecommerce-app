package com.faisalali.ecommerce.exception;

public class InvalidPriceException extends BaseException {
    public InvalidPriceException(String message) {
        super(message, "E400");
    }
}
