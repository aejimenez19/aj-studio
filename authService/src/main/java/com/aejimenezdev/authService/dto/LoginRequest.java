package com.aejimenezdev.authService.dto;

public record LoginRequest(
        String email,
        String password
) {
}
