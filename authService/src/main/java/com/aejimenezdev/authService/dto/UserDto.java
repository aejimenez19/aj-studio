package com.aejimenezdev.authService.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
@Builder
public class UserDto {
    private Long id;
    private String fullName;
    private String email;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private Set<RoleDto> roles = new HashSet<>();
}
