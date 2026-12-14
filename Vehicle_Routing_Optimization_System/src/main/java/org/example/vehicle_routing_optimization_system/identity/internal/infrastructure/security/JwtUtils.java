package org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    // Cheia secretă trebuie să aibă minimum 256 de biți (32 de caractere) pentru algoritmul HS256
    private final String jwtSecret;
    private final long jwtExpirationMs;

    public JwtUtils(@Value("${security.jwt.secret}") String jwtSecret,
                    @Value("${security.jwt.expiration-ms:86400000}") long jwtExpirationMs) {
        if (jwtSecret.length() < 32) {
            throw new IllegalArgumentException("security.jwt.secret must contain at least 32 characters");
        }
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateJwtToken(UserDetails userDetails, Long personId) {
        var token = Jwts.builder()
                .subject(userDetails.getUsername());
        if (personId != null) {
            token.claim("personId", personId);
        }
        return token
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    public String getEmailFromJwtToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public Long getPersonIdFromJwtToken(String token) {
        Object personId = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("personId");
        return personId instanceof Number number ? number.longValue() : null;
    }

    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(authToken);
            return true;
        } catch (JwtException e) {
            logger.debug("JWT validation failed: {}", e.getMessage());
        }
        return false;
    }
}