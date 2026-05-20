package com.vladb.gamecore_app.service;

import com.vladb.gamecore_app.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secretKey;

    public String generateJwtToken(User user) {
        log.info("Generating JWT token for user: {}", user.getEmail());
        String token = Jwts.builder()
                .subject(user.getEmail())
                .claim("id", user.getUserId())
                .claim("role", user.getRoleName())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
                .signWith(getSigningKey())
                .compact();
        log.info("JWT token generated for user: {}", user.getEmail());
        return token;
    }

    public String extractEmailFromJwtToken(String token) {
        log.debug("Extracting email from JWT token");
        return extractClaims(token).getSubject();
    }

    public Integer extractUserIdFromJwtToken(String token) {
        log.debug("Extracting user id from JWT token");
        return extractClaims(token).get("id", Integer.class);
    }

    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);
            log.debug("JWT token is valid");
            return true;
        } catch (Exception e) {
            log.warn("JWT token is invalid: {}", e.getMessage());
            return false;
        }
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }
}
