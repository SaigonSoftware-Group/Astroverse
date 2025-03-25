package com.mongodb.apigateway.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;
import java.util.List;

public class JwtUtil {
    // Use a static final key that's consistent across the application
    private static final Key SIGNING_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    
    // Method to expose the signing key for the JwtDecoder
    public static Key getSigningKey() {
        return SIGNING_KEY;
    }
    
    // Your existing methods using the same SIGNING_KEY for generating tokens
    public static String generateAccessToken(String accountId, List<String> roleNameList) {
        return Jwts.builder()
                .setSubject(accountId)
                .claim("roles", roleNameList)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour
                .signWith(SIGNING_KEY)
                .compact();
    }
    
    public static String generateRefreshToken(String accountId) {
        return Jwts.builder()
                .setSubject(accountId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24 * 7)) // 7 days
                .signWith(SIGNING_KEY)
                .compact();
    }
}