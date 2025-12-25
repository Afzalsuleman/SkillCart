package com.skillcart.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

/**
 * Utility class for JWT token operations.
 * Used by auth-service for token generation and by other services for validation.
 */
@Slf4j
public class JwtUtils {

    /**
     * Generates a JWT token
     *
     * @param subject    the subject (typically user ID)
     * @param claims     additional claims to include
     * @param secret     the secret key for signing
     * @param expiryMs   expiry time in milliseconds
     * @return generated JWT token
     */
    public static String generateToken(String subject, Map<String, Object> claims,
                                        String secret, long expiryMs) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiryMs);

        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
                .subject(subject)
                .claims(claims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * Parses and validates a JWT token
     *
     * @param token  the JWT token to parse
     * @param secret the secret key for validation
     * @return parsed claims
     */
    public static Claims parseToken(String token, String secret) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Validates if a token is expired
     *
     * @param claims the token claims
     * @return true if token is expired
     */
    public static boolean isTokenExpired(Claims claims) {
        return claims.getExpiration().before(new Date());
    }

    /**
     * Extracts subject (user ID) from claims
     */
    public static String getSubject(Claims claims) {
        return claims.getSubject();
    }

    /**
     * Extracts a claim value
     */
    public static Object getClaim(Claims claims, String claimName) {
        return claims.get(claimName);
    }

    /**
     * Extracts role from claims
     */
    public static String getRole(Claims claims) {
        return (String) claims.get("role");
    }
}
