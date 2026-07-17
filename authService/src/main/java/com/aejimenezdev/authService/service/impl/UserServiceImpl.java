package com.aejimenezdev.authService.service.impl;

import com.aejimenezdev.authService.dto.UserDto;
import com.aejimenezdev.authService.dto.UserRegisterDto;
import com.aejimenezdev.authService.exception.EmailAlreadyExistsException;
import com.aejimenezdev.authService.exception.RoleNotFoundException;
import com.aejimenezdev.authService.exception.UserAlreadyDisabledException;
import com.aejimenezdev.authService.exception.UserNotFoundException;
import com.aejimenezdev.authService.mapper.UserMapper;
import com.aejimenezdev.authService.model.ERole;
import com.aejimenezdev.authService.model.User;
import com.aejimenezdev.authService.repository.RoleRepository;
import com.aejimenezdev.authService.repository.UserRepository;
import com.aejimenezdev.authService.service.UserService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
        ERole roleName;

        try {
            roleName = ERole.valueOf(newUser.getRole());
        } catch (IllegalArgumentException ex) {
            throw new RoleNotFoundException(
                    "Invalid role: " + newUser.getRole()
            );
        }


        var role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RoleNotFoundException("Role not found"));

        if (userRepository.existsByEmail(newUser.getEmail())) {
            throw new EmailAlreadyExistsException("User with email " + newUser.getEmail() + " already exists");
        }

        var user = userMapper.toEntity(newUser);
        user.getRoles().add(role);
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDto> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toUserDto);
    }

    @Override
    @Transactional
    public void disableUser(Long id) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (!user.getIsActive()) {
            throw new UserAlreadyDisabledException("User with id " + id + " is already disabled");
        }
        user.setIsActive(false);
    }


}
