package com.aejimenezdev.authService.service.impl;

import com.aejimenezdev.authService.dto.UserRegisterDto;
import com.aejimenezdev.authService.mapper.UserMapper;
import com.aejimenezdev.authService.repository.RoleRepository;
import com.aejimenezdev.authService.repository.UserRepository;
import com.aejimenezdev.authService.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, UserMapper userMapper) {
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public void createUser(UserRegisterDto newUser) {
        var role = roleRepository.findByName(newUser.getRole()).orElseThrow(() -> new RuntimeException("Role not found"));

        if (userRepository.existsByEmail(newUser.getEmail())) {
            throw new RuntimeException("User with email " + newUser.getEmail() + " already exists");
        }

        var user = userMapper.toEntity(newUser);
        user.getRoles().add(role);
        userRepository.save(user);
    }


}
