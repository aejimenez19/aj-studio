package com.aejimenezdev.authService.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        Long expiresIn
) {
}
