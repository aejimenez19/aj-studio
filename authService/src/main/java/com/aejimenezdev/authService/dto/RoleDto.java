package com.aejimenezdev.authService.dto;

import lombok.Builder;

@Builder
public record RoleDto(Long id, String name, String description) {
}
