package com.aejimenezdev.authService.service.impl;

import com.aejimenezdev.authService.dto.RoleDto;
import com.aejimenezdev.authService.dto.UserDto;
import com.aejimenezdev.authService.dto.UserRegisterDto;
import com.aejimenezdev.authService.dto.UserUpdateDto;
import com.aejimenezdev.authService.exception.EmailAlreadyExistsException;
import com.aejimenezdev.authService.exception.RoleNotFoundException;
import com.aejimenezdev.authService.exception.UserAlreadyDisabledException;
import com.aejimenezdev.authService.exception.UserAlreadyEnabledException;
import com.aejimenezdev.authService.exception.UserNotFoundException;
import com.aejimenezdev.authService.mapper.UserMapper;
import com.aejimenezdev.authService.model.ERole;
import com.aejimenezdev.authService.model.Role;
import com.aejimenezdev.authService.model.User;
import com.aejimenezdev.authService.repository.RoleRepository;
import com.aejimenezdev.authService.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private UserRegisterDto registerDto;
    private User userEntity;
    private User userWithRoles;
    private Role role;
    private UserDto userDto;
    private final LocalDateTime now = LocalDateTime.now();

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
        role = Role.builder().id(1L).name(ERole.ROLE_ADMIN).description("Admin role").build();
        userWithRoles = User.builder()
                .id(1L)
                .fullName(FULL_NAME)
                .email(EMAIL)
                .isActive(true)
                .createdAt(now)
                .roles(Set.of(role))
                .build();
        userDto = UserDto.builder()
                .id(1L)
                .fullName(FULL_NAME)
                .email(EMAIL)
                .isActive(true)
                .createdAt(now)
                .roles(Set.of(RoleDto.builder()
                        .id(1L)
                        .name(ROLE_NAME)
                        .description("Admin role")
                        .build()))
                .build();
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

    @Nested
    class GetAllUsers {

        private final Pageable pageable = PageRequest.of(0, 20);

        @Nested
        class Success {

            @Test
            void shouldReturnPaginatedUsers_whenUsersExist() {
                var userPage = new PageImpl<>(List.of(userWithRoles), pageable, 1);
                when(userRepository.findAll(pageable)).thenReturn(userPage);
                when(userMapper.toUserDto(userWithRoles)).thenReturn(userDto);

                var result = userService.getAllUsers(pageable);

                assertThat(result).isNotEmpty();
                assertThat(result.getTotalElements()).isEqualTo(1);
                assertThat(result.getContent().getFirst())
                        .returns(userDto.getId(), UserDto::getId)
                        .returns(userDto.getFullName(), UserDto::getFullName)
                        .returns(userDto.getEmail(), UserDto::getEmail);
                verify(userRepository).findAll(pageable);
                verify(userMapper).toUserDto(userWithRoles);
            }
        }

        @Nested
        class EmptyResult {

            @Test
            void shouldReturnEmptyPage_whenNoUsersExist() {
                var emptyPage = new PageImpl<User>(List.of(), pageable, 0);
                when(userRepository.findAll(pageable)).thenReturn(emptyPage);

                var result = userService.getAllUsers(pageable);

                assertThat(result).isEmpty();
                assertThat(result.getTotalElements()).isZero();
                verify(userRepository).findAll(pageable);
                verify(userMapper, never()).toUserDto(any());
            }
        }

        @Nested
        class PageablePropagation {

            @Test
            void shouldPassPageableToRepository() {
                var customPageable = PageRequest.of(2, 10);
                when(userRepository.findAll(customPageable)).thenReturn(Page.<User>empty());

                userService.getAllUsers(customPageable);

                var captor = ArgumentCaptor.forClass(Pageable.class);
                verify(userRepository).findAll(captor.capture());
                assertThat(captor.getValue())
                        .returns(2, Pageable::getPageNumber)
                        .returns(10, Pageable::getPageSize);
            }
        }
    }

    @Nested
    class DisableUser {

        private static final Long USER_ID = 1L;

        @Nested
        class Success {

            @Test
            void shouldDisableUser_whenUserIsActive() {
                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userWithRoles));

                userService.disableUser(USER_ID);

                assertThat(userWithRoles.getIsActive()).isFalse();
                verify(userRepository).findById(USER_ID);
            }
        }

        @Nested
        class UserNotFound {

            @Test
            void shouldThrowException_whenUserDoesNotExist() {
                when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> userService.disableUser(USER_ID))
                        .isInstanceOf(UserNotFoundException.class)
                        .hasMessage("User not found with id: " + USER_ID);

                verify(userRepository).findById(USER_ID);
                verify(userRepository, never()).save(any());
            }
        }

        @Nested
        class AlreadyDisabled {

            @Test
            void shouldThrowException_whenUserIsAlreadyDisabled() {
                var disabledUser = User.builder()
                        .id(USER_ID)
                        .fullName(FULL_NAME)
                        .email(EMAIL)
                        .isActive(false)
                        .build();
                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(disabledUser));

                assertThatThrownBy(() -> userService.disableUser(USER_ID))
                        .isInstanceOf(UserAlreadyDisabledException.class)
                        .hasMessage("User with id " + USER_ID + " is already disabled");

                verify(userRepository).findById(USER_ID);
                verify(userRepository, never()).save(any());
            }
        }
    }

    @Nested
    class EnableUser {

        private static final Long USER_ID = 1L;

        @Nested
        class Success {

            @Test
            void shouldEnableUser_whenUserIsDisabled() {
                var disabledUser = User.builder()
                        .id(USER_ID)
                        .fullName(FULL_NAME)
                        .email(EMAIL)
                        .isActive(false)
                        .build();
                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(disabledUser));

                userService.enableUser(USER_ID);

                assertThat(disabledUser.getIsActive()).isTrue();
                verify(userRepository).findById(USER_ID);
            }
        }

        @Nested
        class UserNotFound {

            @Test
            void shouldThrowException_whenUserDoesNotExist() {
                when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> userService.enableUser(USER_ID))
                        .isInstanceOf(UserNotFoundException.class)
                        .hasMessage("User not found with id: " + USER_ID);

                verify(userRepository).findById(USER_ID);
                verify(userRepository, never()).save(any());
            }
        }

        @Nested
        class AlreadyEnabled {

            @Test
            void shouldThrowException_whenUserIsAlreadyEnabled() {
                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userWithRoles));

                assertThatThrownBy(() -> userService.enableUser(USER_ID))
                        .isInstanceOf(UserAlreadyEnabledException.class)
                        .hasMessage("User with id " + USER_ID + " is already enabled");

                verify(userRepository).findById(USER_ID);
                verify(userRepository, never()).save(any());
            }
        }
    }

    @Nested
    class UpdateUser {

        private static final Long USER_ID = 1L;
        private static final String NEW_FULL_NAME = "Updated Name";
        private static final String NEW_EMAIL = "updated@example.com";
        private static final String NEW_PASSWORD = "newPassword123";
        private static final String NEW_ROLE_NAME = "ROLE_ADMIN";

        private UserUpdateDto updateDto;
        private User userToUpdate;
        private UserDto expectedDto;

        @BeforeEach
        void setUp() {
            updateDto = new UserUpdateDto();
            userToUpdate = User.builder()
                    .id(USER_ID)
                    .fullName(FULL_NAME)
                    .email(EMAIL)
                    .password("encoded-password")
                    .isActive(true)
                    .createdAt(now)
                    .roles(new java.util.HashSet<>())
                    .build();
            expectedDto = UserDto.builder()
                    .id(USER_ID)
                    .fullName(NEW_FULL_NAME)
                    .email(NEW_EMAIL)
                    .isActive(true)
                    .createdAt(now)
                    .roles(Set.of(RoleDto.builder()
                            .id(1L)
                            .name(NEW_ROLE_NAME)
                            .description("Admin role")
                            .build()))
                    .build();
        }

        @Nested
        class Success {

            @Test
            void shouldUpdateAllFields_whenAllFieldsAreProvided() {
                updateDto.setFullName(NEW_FULL_NAME);
                updateDto.setEmail(NEW_EMAIL);
                updateDto.setPassword(NEW_PASSWORD);
                updateDto.setRole(NEW_ROLE_NAME);
                updateDto.setIsActive(true);

                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userToUpdate));
                when(userRepository.existsByEmail(NEW_EMAIL)).thenReturn(false);
                when(roleRepository.findByName(ERole.ROLE_ADMIN)).thenReturn(Optional.of(role));
                when(passwordEncoder.encode(NEW_PASSWORD)).thenReturn("encoded-new-password");
                when(userMapper.toUserDto(userToUpdate)).thenReturn(expectedDto);

                var result = userService.updateUser(USER_ID, updateDto);

                assertThat(result)
                        .returns(expectedDto.getId(), UserDto::getId)
                        .returns(expectedDto.getFullName(), UserDto::getFullName)
                        .returns(expectedDto.getEmail(), UserDto::getEmail)
                        .returns(expectedDto.getIsActive(), UserDto::getIsActive);
                assertThat(userToUpdate.getFullName()).isEqualTo(NEW_FULL_NAME);
                assertThat(userToUpdate.getEmail()).isEqualTo(NEW_EMAIL);
                assertThat(userToUpdate.getPassword()).isEqualTo("encoded-new-password");
                assertThat(userToUpdate.getIsActive()).isTrue();
                assertThat(userToUpdate.getRoles()).containsExactly(role);
                verify(userRepository).findById(USER_ID);
                verify(passwordEncoder).encode(NEW_PASSWORD);
                verify(userMapper).toUserDto(userToUpdate);
            }

            @Test
            void shouldPartiallyUpdate_whenOnlySomeFieldsAreProvided() {
                updateDto.setFullName(NEW_FULL_NAME);

                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userToUpdate));
                when(userMapper.toUserDto(userToUpdate)).thenReturn(expectedDto);

                userService.updateUser(USER_ID, updateDto);

                assertThat(userToUpdate.getFullName()).isEqualTo(NEW_FULL_NAME);
                assertThat(userToUpdate.getEmail()).isEqualTo(EMAIL);
                assertThat(userToUpdate.getPassword()).isEqualTo("encoded-password");
                verify(userRepository).findById(USER_ID);
                verify(userMapper).toUserDto(userToUpdate);
            }

            @Test
            void shouldActivateUser_whenIsActiveIsTrue() {
                userToUpdate.setIsActive(false);
                updateDto.setIsActive(true);

                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userToUpdate));
                when(userMapper.toUserDto(userToUpdate)).thenReturn(expectedDto);

                userService.updateUser(USER_ID, updateDto);

                assertThat(userToUpdate.getIsActive()).isTrue();
                verify(userRepository).findById(USER_ID);
            }
        }

        @Nested
        class UserNotFound {

            @Test
            void shouldThrowException_whenUserDoesNotExist() {
                when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> userService.updateUser(USER_ID, updateDto))
                        .isInstanceOf(UserNotFoundException.class)
                        .hasMessage("User not found with id: " + USER_ID);

                verify(userRepository).findById(USER_ID);
            }
        }

        @Nested
        class EmailAlreadyExists {

            @Test
            void shouldThrowException_whenNewEmailBelongsToAnotherUser() {
                updateDto.setEmail(NEW_EMAIL);

                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userToUpdate));
                when(userRepository.existsByEmail(NEW_EMAIL)).thenReturn(true);

                assertThatThrownBy(() -> userService.updateUser(USER_ID, updateDto))
                        .isInstanceOf(EmailAlreadyExistsException.class)
                        .hasMessage("User with email " + NEW_EMAIL + " already exists");

                verify(userRepository).findById(USER_ID);
                verify(userRepository).existsByEmail(NEW_EMAIL);
            }

            @Test
            void shouldNotThrow_whenNewEmailIsSameAsCurrent() {
                updateDto.setEmail(EMAIL);

                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userToUpdate));
                when(userMapper.toUserDto(userToUpdate)).thenReturn(expectedDto);

                userService.updateUser(USER_ID, updateDto);

                assertThat(userToUpdate.getEmail()).isEqualTo(EMAIL);
                verify(userRepository).findById(USER_ID);
                verify(userRepository, never()).existsByEmail(anyString());
            }
        }

        @Nested
        class RoleNotFound {

            @Test
            void shouldThrowException_whenRoleDoesNotExistInDatabase() {
                updateDto.setRole(NEW_ROLE_NAME);

                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userToUpdate));
                when(roleRepository.findByName(ERole.ROLE_ADMIN)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> userService.updateUser(USER_ID, updateDto))
                        .isInstanceOf(RoleNotFoundException.class)
                        .hasMessage("Role not found");

                verify(userRepository).findById(USER_ID);
                verify(roleRepository).findByName(ERole.ROLE_ADMIN);
            }
        }

        @Nested
        class InvalidRole {

            @Test
            void shouldThrowException_whenRoleIsNotValidEnum() {
                updateDto.setRole("INVALID_ROLE");

                when(userRepository.findById(USER_ID)).thenReturn(Optional.of(userToUpdate));

                assertThatThrownBy(() -> userService.updateUser(USER_ID, updateDto))
                        .isInstanceOf(RoleNotFoundException.class)
                        .hasMessage("Invalid role: INVALID_ROLE");

                verify(userRepository).findById(USER_ID);
                verify(roleRepository, never()).findByName(any());
            }
        }
    }
}
