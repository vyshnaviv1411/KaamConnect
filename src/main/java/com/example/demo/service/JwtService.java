
package com.example.demo.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationTime;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms}") long expirationTime) {

        if (expirationTime <= 0) {
            throw new IllegalArgumentException(
                    "JWT expiration time must be greater than zero");
        }

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationTime = expirationTime;
    }

    // Generate JWT token
    public String generateToken(User user) {

        if (user == null || user.getUserId() == null
                || user.getEmail() == null || user.getRole() == null) {

            throw new IllegalArgumentException(
                    "Valid user details are required to generate JWT");
        }

        Date issuedAt = new Date();

        Date expirationDate = new Date(
                issuedAt.getTime() + expirationTime);

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getUserId())
                .claim("role", user.getRole().name())
                .issuedAt(issuedAt)
                .expiration(expirationDate)
                .signWith(secretKey)
                .compact();
    }

    // Extract email from token
    public String extractEmail(String token) {
        return getClaims(token).getSubject();
    }

    // Extract user role from token
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    // Extract user ID from token
    public Long extractUserId(String token) {
        return getClaims(token).get("userId", Long.class);
    }

    // Validate token
    public boolean isTokenValid(String token, String email) {

        try {
            Claims claims = getClaims(token);

            return claims.getSubject() != null
                    && claims.getSubject().equals(email)
                    && claims.getExpiration() != null;

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Extract all claims after signature and expiration validation
    private Claims getClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
