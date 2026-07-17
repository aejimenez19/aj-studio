package com.aejimenezdev.authService.exception;

public class UserAlreadyDisabledException extends RuntimeException {
    public UserAlreadyDisabledException(String message) {
        super(message);
    }
}
