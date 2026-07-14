package com.aejimenezdev.authService.service.impl;

import com.aejimenezdev.authService.dto.LoginRequest;
import com.aejimenezdev.authService.dto.LoginResponse;
import com.aejimenezdev.authService.exception.InactiveAccountException;
import com.aejimenezdev.authService.exception.InvalidCredentialsException;
import com.aejimenezdev.authService.model.ERole;
import com.aejimenezdev.authService.model.Role;
import com.aejimenezdev.authService.model.User;
import com.aejimenezdev.authService.repository.UserRepository;
import com.aejimenezdev.authService.service.JwtSevice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class AuthenticationServiceImplTest {

    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "password123";
    private static final String ENCODED_PASSWORD = "$2a$10$encoded";
    private static final String JWT_TOKEN = "jwt-token";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtSevice jwtService;

    @InjectMocks
    private AuthenticationServiceImpl authService;

    private User activeUser;

    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        loginRequest = new LoginRequest(EMAIL, PASSWORD);
        activeUser = User.builder()
                .id(1L)
                .email(EMAIL)
                .password(ENCODED_PASSWORD)
                .isActive(true)
                .roles(Set.of(Role.builder().name(ERole.ROLE_ADMIN).build()))
                .build();
    }

    @Nested
    class Login {

        @Nested
        class Success {

            @Test
            void shouldReturnLoginResponse_whenCredentialsAreValid() {
                when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser));
                when(passwordEncoder.matches(PASSWORD, ENCODED_PASSWORD)).thenReturn(true);
                when(jwtService.generateAccessToken(activeUser)).thenReturn(JWT_TOKEN);

                var result = authService.login(loginRequest);

                assertThat(result)
                        .returns(JWT_TOKEN, LoginResponse::accessToken)
                        .returns("Bearer", LoginResponse::tokenType)
                        .returns(900L, LoginResponse::expiresIn);
            }
        }

        @Nested
        class EmailNotFound {

            @Test
            void shouldThrowException_whenEmailDoesNotExist() {
                when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

                assertThatThrownBy(() -> authService.login(loginRequest))
                        .isInstanceOf(InvalidCredentialsException.class)
                        .hasMessage("Invalid credentials");
            }
        }

        @Nested
        class InactiveAccount {

            @Test
            void shouldThrowException_whenAccountIsNotActive() {
                activeUser.setIsActive(false);
                when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser));

                assertThatThrownBy(() -> authService.login(loginRequest))
                        .isInstanceOf(InactiveAccountException.class)
                        .hasMessage("Account is inactive");
            }
        }

        @Nested
        class PasswordMismatch {

            @Test
            void shouldThrowException_whenPasswordIsIncorrect() {
                when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(activeUser));
                when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

                assertThatThrownBy(() -> authService.login(loginRequest))
                        .isInstanceOf(InvalidCredentialsException.class)
                        .hasMessage("Invalid credentials");
            }
        }
    }
}
