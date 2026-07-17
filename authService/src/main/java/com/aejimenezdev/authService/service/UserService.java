package com.aejimenezdev.authService.service;

import com.aejimenezdev.authService.dto.UserDto;
import com.aejimenezdev.authService.dto.UserRegisterDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    void createUser(UserRegisterDto user);
    Page<UserDto> getAllUsers(Pageable pageable);
    void disableUser(Long id);
}
