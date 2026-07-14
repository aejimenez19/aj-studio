package com.aejimenezdev.authService.service.impl;

import com.aejimenezdev.authService.model.ERole;
import com.aejimenezdev.authService.model.Role;
import com.aejimenezdev.authService.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceImplTest {

    private static final String VALID_SECRET = "mySuperSecretKeyForJwt256BitsMinimumLength!!";

    private JwtServiceImpl jwtService;

    private SecretKey secretKey;

    @BeforeEach
    void setUp() {
        jwtService = new JwtServiceImpl();
        ReflectionTestUtils.setField(jwtService, "jwtSecretKey", VALID_SECRET);
        secretKey = Keys.hmacShaKeyFor(VALID_SECRET.getBytes(StandardCharsets.UTF_8));
    }

    private User createUserWithRoles(ERole... roles) {
        var roleSet = Stream.of(roles)
                .map(r -> Role.builder().name(r).build())
                .collect(Collectors.toSet());
        return User.builder()
                .id(1L)
                .email("test@example.com")
                .roles(roleSet)
                .build();
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Nested
    class GenerateAccessToken {

        @Nested
        class SubjectClaim {

            @Test
            void shouldUseUserIdAsSubject() {
                var user = createUserWithRoles(ERole.ROLE_ADMIN);
                var token = jwtService.generateAccessToken(user);
                var claims = parseToken(token);
                assertThat(claims.getSubject()).isEqualTo("1");
            }
        }

        @Nested
        class EmailClaim {

            @Test
            void shouldIncludeUserEmail() {
                var user = createUserWithRoles(ERole.ROLE_ADMIN);
                var token = jwtService.generateAccessToken(user);
                var claims = parseToken(token);
                assertThat(claims.get("email", String.class)).isEqualTo("test@example.com");
            }
        }

        @Nested
        class RolesClaim {

            @Test
            void shouldIncludeSingleRole() {
                var user = createUserWithRoles(ERole.ROLE_ADMIN);
                var token = jwtService.generateAccessToken(user);
                var claims = parseToken(token);
                assertThat(claims.get("roles")).asList().containsExactly("ROLE_ADMIN");
            }
        }

        @Nested
        class Expiration {

            @Test
            void shouldBeSetToSixtySecondsFromNow() {
                var user = createUserWithRoles(ERole.ROLE_ADMIN);
                var token = jwtService.generateAccessToken(user);
                var claims = parseToken(token);
                var exp = claims.getExpiration().toInstant();
                var now = Instant.now();
                assertThat(exp).isAfter(now.plusSeconds(898)).isBefore(now.plusSeconds(902));
            }
        }

        @Nested
        class ErrorHandling {

            @Test
            void shouldThrowException_WhenUserIsNull() {
                assertThatThrownBy(() -> jwtService.generateAccessToken(null))
                        .isInstanceOf(NullPointerException.class);
            }

            @Test
            void shouldThrowException_WhenSecretKeyIsTooShort() {
                jwtService = new JwtServiceImpl();
                ReflectionTestUtils.setField(jwtService, "jwtSecretKey", "too-short");
                var user = createUserWithRoles(ERole.ROLE_ADMIN);
                assertThatThrownBy(() -> jwtService.generateAccessToken(user))
                        .isInstanceOf(WeakKeyException.class);
            }
        }
    }
}
