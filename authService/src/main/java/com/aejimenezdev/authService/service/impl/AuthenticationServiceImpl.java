package com.aejimenezdev.authService.service.impl;

import com.aejimenezdev.authService.dto.LoginRequest;
import com.aejimenezdev.authService.dto.LoginResponse;
import com.aejimenezdev.authService.exception.InactiveAccountException;
import com.aejimenezdev.authService.exception.InvalidCredentialsException;
import com.aejimenezdev.authService.repository.UserRepository;
import com.aejimenezdev.authService.service.AuthenticationService;
import com.aejimenezdev.authService.service.JwtSevice;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtSevice jwtService;

    public AuthenticationServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtSevice jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }


    @Override
    public LoginResponse login(LoginRequest request) {
        var user = userRepository.findByEmail(request.email()).orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));
        if (!user.getIsActive()) {
            throw new InactiveAccountException("Account is inactive");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        var accessToken = jwtService.generateAccessToken(user);
        return new LoginResponse(accessToken, "Bearer", 900L);
    }
}
