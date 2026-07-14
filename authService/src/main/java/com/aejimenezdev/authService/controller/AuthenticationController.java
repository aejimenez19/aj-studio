package com.aejimenezdev.authService.controller;

import com.aejimenezdev.authService.dto.LoginRequest;
import com.aejimenezdev.authService.dto.LoginResponse;
import com.aejimenezdev.authService.service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;


    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        var response = authenticationService.login(request);
        return ResponseEntity.ok(response);
    }


}
