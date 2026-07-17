package com.aejimenezdev.authService.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
public class UserUpdateDto {
    private String fullName;
    private String email;
    private String password;
    private String role;
    private Boolean isActive;
}
