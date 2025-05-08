package com.mongodb.apigateway.config;

import com.mongodb.apigateway.utils.JwtUtil;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.Key;

@Configuration
public class JwtConfiguration {
    
    @Value("${jwt.rt-secret}")
    private String jwtRTSecret;

    @Value("${jwt.at-secret}")
    private String jwtATSecret;
    
    @Bean
    public JwtUtil jwtUtil() {
        // Initialize keys and set them in JwtUtil
        Key atKey = Keys.hmacShaKeyFor(jwtATSecret.getBytes());
        Key rtKey = Keys.hmacShaKeyFor(jwtRTSecret.getBytes());
        
        JwtUtil.initializeKeys(atKey, rtKey);
        return new JwtUtil();
    }
}