package com.aejimenezdev.authService.service;

import com.aejimenezdev.authService.model.User;

public interface JwtSevice {

    String generateAccessToken(User user);
}
