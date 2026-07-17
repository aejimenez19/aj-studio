package com.aejimenezdev.authService.service;

import com.aejimenezdev.authService.dto.UserDto;
import com.aejimenezdev.authService.dto.UserRegisterDto;
import com.aejimenezdev.authService.dto.UserUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    void createUser(UserRegisterDto user);
    Page<UserDto> getAllUsers(Pageable pageable);
    void disableUser(Long id);
    void enableUser(Long id);
    UserDto updateUser(Long id, UserUpdateDto dto);
}
