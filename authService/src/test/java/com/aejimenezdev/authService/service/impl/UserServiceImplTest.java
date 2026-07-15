package com.aejimenezdev.authService.service.impl;

import com.aejimenezdev.authService.dto.UserRegisterDto;
import com.aejimenezdev.authService.exception.EmailAlreadyExistsException;
import com.aejimenezdev.authService.exception.RoleNotFoundException;
import com.aejimenezdev.authService.mapper.UserMapper;
import com.aejimenezdev.authService.model.ERole;
import com.aejimenezdev.authService.model.Role;
import com.aejimenezdev.authService.model.User;
import com.aejimenezdev.authService.repository.RoleRepository;
import com.aejimenezdev.authService.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplTest {

    private static final String EMAIL = "test@example.com";
    private static final String ROLE_NAME = "ROLE_ADMIN";
    private static final String FULL_NAME = "Test User";
    private static final String PASSWORD = "password123";

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private UserRegisterDto registerDto;
    private User userEntity;
    private Role role;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        registerDto = new UserRegisterDto(FULL_NAME, PASSWORD, EMAIL, ROLE_NAME);
        userEntity = User.builder()
                .fullName(FULL_NAME)
                .email(EMAIL)
                .password("encoded-password")
                .isActive(true)
                .roles(new java.util.HashSet<>())
                .build();
        role = Role.builder().name(ERole.ROLE_ADMIN).build();
    }

    @Nested
    class CreateUser {

        @Nested
        class Success {

            @Test
            void shouldCreateUser_whenDataIsValid() {
                when(roleRepository.findByName(ERole.ROLE_ADMIN)).thenReturn(Optional.of(role));
                when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
                when(userMapper.toEntity(registerDto)).thenReturn(userEntity);

                userService.createUser(registerDto);

                verify(userRepository).save(userEntity);
            }
        }

        @Nested
        class RoleNotFound {

            @Test
            void shouldThrowException_whenRoleDoesNotExist() {
                when(roleRepository.findByName(ERole.ROLE_ADMIN)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> userService.createUser(registerDto))
                        .isInstanceOf(RoleNotFoundException.class)
                        .hasMessage("Role not found");

                verify(userRepository, never()).save(any());
            }
        }

        @Nested
        class InvalidRole {

            @Test
            void shouldThrowException_whenRoleIsNotValidEnum() {
                registerDto.setRole("INVALID_ROLE");

                assertThatThrownBy(() -> userService.createUser(registerDto))
                        .isInstanceOf(RoleNotFoundException.class)
                        .hasMessage("Invalid role: INVALID_ROLE");

                verify(userRepository, never()).save(any());
            }
        }

        @Nested
        class EmailAlreadyExists {

            @Test
            void shouldThrowException_whenEmailAlreadyExists() {
                when(roleRepository.findByName(ERole.ROLE_ADMIN)).thenReturn(Optional.of(role));
                when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

                assertThatThrownBy(() -> userService.createUser(registerDto))
                        .isInstanceOf(EmailAlreadyExistsException.class)
                        .hasMessage("User with email " + EMAIL + " already exists");

                verify(userRepository, never()).save(any());
            }
        }
    }
}
