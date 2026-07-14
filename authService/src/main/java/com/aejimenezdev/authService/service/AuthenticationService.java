package com.aejimenezdev.authService.service;

import com.aejimenezdev.authService.dto.LoginRequest;
import com.aejimenezdev.authService.dto.LoginResponse;

public interface AuthenticationService {
    LoginResponse login(LoginRequest request);
}

