package com.faisalali.ecommerce.exception;

public class ProductNotFoundException extends BaseException {
    public ProductNotFoundException(String message) {
        super(message, "PROD_404");
    }
}
