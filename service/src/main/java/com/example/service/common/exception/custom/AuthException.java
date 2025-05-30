package com.example.service.common.exception.custom;

public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
