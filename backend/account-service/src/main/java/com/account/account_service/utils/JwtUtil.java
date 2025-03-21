package com.account.account_service.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.util.List;

public class JwtUtil {
    // This should be the same key used in the API Gateway
    private static final Key SIGNING_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // Access token validity (15 minutes)
    // private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000;

    // Access token validity (24 hours)
    private static final long ACCESS_TOKEN_VALIDITY = 24 * 60 * 60 * 1000;

    // Refresh token validity (7 days)
    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000;

    public static String generateAccessToken(String accountId, List<String> roles) {
        return Jwts.builder()
                .setSubject(accountId)
                .claim("roles", roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TOKEN_VALIDITY))
                .signWith(SIGNING_KEY)
                .compact();
    }

    public static String generateRefreshToken(String accountId) {
        return Jwts.builder()
                .setSubject(accountId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TOKEN_VALIDITY))
                .signWith(SIGNING_KEY)
                .compact();
    }

    // For API Gateway to access the signing key
    public static Key getSigningKey() {
        return SIGNING_KEY;
    }

    // Add these to JwtUtil.java if they don't exist
    public static long getAccessTokenValidity() {
        return ACCESS_TOKEN_VALIDITY;
    }

    public static long getRefreshTokenValidity() {
        return REFRESH_TOKEN_VALIDITY;
    }

    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SIGNING_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}