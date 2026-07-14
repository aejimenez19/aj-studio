package com.aejimenezdev.authService.service.impl;

import com.aejimenezdev.authService.model.ERole;
import com.aejimenezdev.authService.model.Role;
import com.aejimenezdev.authService.model.User;
import com.aejimenezdev.authService.service.JwtSevice;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;

@Service
public class JwtServiceImpl implements JwtSevice {

    @Value("${jwt.secret}")
    private String jwtSecretKey;

    /**
     * Creates a SecretKey instance from the configured JWT secret.
     * The key is used to sign and verify JWT tokens using HMAC algorithms.
     *
     * @return the SecretKey used for JWT cryptographic operations.
     */
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }


    /**
     * Generates a JWT access token for the given user.
     * The token includes the user's ID, email, and roles as claims.
     * The token is signed with the configured secret key and has a set expiration time.
     *
     * @param user the user for whom the access token is generated
     * @return a signed JWT access token as a String
     */
    @Override
    public String generateAccessToken(User user) {
        return Jwts
                .builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("roles", Set.of(user.getRoles().stream().map(Role::getName).toArray(ERole[]::new)))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000*60*15))
                .signWith(getSecretKey())
                .compact();
    }
}
