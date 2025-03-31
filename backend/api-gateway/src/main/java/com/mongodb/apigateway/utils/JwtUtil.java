package com.mongodb.apigateway.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import java.security.Key;
import java.util.Date;
import java.util.List;

public class JwtUtil {

    public static void initializeKeys(Key atKey, Key rtKey) {
        AT_SIGNING_KEY = atKey;
        RT_SIGNING_KEY = rtKey;
    }

    // Static keys to be initialized in PostConstruct
    private static Key AT_SIGNING_KEY;
    private static Key RT_SIGNING_KEY;

    // Token validity periods
    // private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000; // 15
    // minutes
    private static final long ACCESS_TOKEN_VALIDITY = 1 * 60 * 60 * 1000; // 15 minutes
    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000; // 7 days

    public static String generateAccessToken(String accountId, List<String> roles, long NOW) {
        return Jwts.builder()
                .setSubject(accountId)
                .claim("roles", roles)
                .setIssuedAt(new Date(NOW))
                .setExpiration(new Date(NOW + ACCESS_TOKEN_VALIDITY))
                .signWith(AT_SIGNING_KEY)
                .compact();
    }

    public static String generateRefreshToken(String accountId, long NOW) {
        return Jwts.builder()
                .setSubject(accountId)
                .setIssuedAt(new Date(NOW))
                .setExpiration(new Date(NOW + REFRESH_TOKEN_VALIDITY))
                .signWith(RT_SIGNING_KEY)
                .compact();
    }

    public static Key getATSigningKey() {
        return AT_SIGNING_KEY;
    }

    public static Key getRTSigningKey() {
        return RT_SIGNING_KEY;
    }

    public static long getAccessTokenValidityMillis() {
        return ACCESS_TOKEN_VALIDITY;
    }

    public static long getRefreshTokenValidityMillis() {
        return REFRESH_TOKEN_VALIDITY;
    }

    public static Claims parseRTToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(RT_SIGNING_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public static Claims parseATToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(AT_SIGNING_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}