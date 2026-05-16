package com.ecommerce.cart_checkout.exception;


public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
