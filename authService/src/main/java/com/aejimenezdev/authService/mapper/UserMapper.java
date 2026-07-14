package com.aejimenezdev.authService.mapper;

import com.aejimenezdev.authService.dto.UserRegisterDto;
import com.aejimenezdev.authService.model.User;

import java.time.LocalDateTime;

public class UserMapper {

    public User toEntity(UserRegisterDto dto) {
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setCreatedAt(LocalDateTime.now());
        user.setIsActive(true);
        return user;
    }
}
