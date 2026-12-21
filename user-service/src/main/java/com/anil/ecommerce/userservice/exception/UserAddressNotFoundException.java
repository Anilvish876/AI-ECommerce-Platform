package com.anil.ecommerce.userservice.exception;

public class UserAddressNotFoundException extends RuntimeException {

    public UserAddressNotFoundException(String message) {
        super(message);
    }
}