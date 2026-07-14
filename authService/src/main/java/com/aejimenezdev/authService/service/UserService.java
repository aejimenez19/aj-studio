package com.aejimenezdev.authService.service;

import com.aejimenezdev.authService.dto.UserRegisterDto;

public interface UserService {
    void createUser(UserRegisterDto user);
}
