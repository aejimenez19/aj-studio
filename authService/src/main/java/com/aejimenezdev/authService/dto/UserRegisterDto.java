package com.aejimenezdev.authService.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
public class UserRegisterDto {
    private String fullName;
    private String password;
    private String email;
    private String role;
}
