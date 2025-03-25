package com.mongodb.apigateway.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.util.List;

public class JwtUtil {
    private static final Key SIGNING_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // Access token validity (15 minutes)
    // private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000;

    // Access token validity (24 hours)
    private static final long ACCESS_TOKEN_VALIDITY = 24 * 60 * 60 * 1000;

    // Refresh token validity (7 days)
    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000;

    private static final long NOW = System.currentTimeMillis();

    private static final Date ACCESS_TOKEN_EXPIRY = new Date(NOW + ACCESS_TOKEN_VALIDITY);
    private static final Date REFRESH_TOKEN_EXPIRY = new Date(NOW + REFRESH_TOKEN_VALIDITY);

    public static String generateAccessToken(String accountId, List<String> roles) {
        return Jwts.builder()
                .setSubject(accountId)
                .claim("roles", roles)
                .setIssuedAt(new Date(NOW))
                .setExpiration(ACCESS_TOKEN_EXPIRY)
                .signWith(SIGNING_KEY)
                .compact();
    }

    public static String generateRefreshToken(String accountId) {
        return Jwts.builder()
                .setSubject(accountId)
                .setIssuedAt(new Date(NOW))
                .setExpiration(REFRESH_TOKEN_EXPIRY)
                .signWith(SIGNING_KEY)
                .compact();
    }

    public static Key getSigningKey() {
        return SIGNING_KEY;
    }

    public static long getAccessTokenExpiryMillis() {
        return NOW + ACCESS_TOKEN_VALIDITY;
    }

    public static long getRefreshTokenExpiryMillis() {
        return NOW + REFRESH_TOKEN_VALIDITY;
    }

    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SIGNING_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}