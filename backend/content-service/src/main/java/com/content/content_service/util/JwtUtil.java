package com.content.content_service.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.Map;

@Component
public class JwtUtil {
    // This class is a placeholder for JWT utility methods.
    // only decode the front token
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Decode JWT payload without verifying signature
     */
    public Map<String, Object> decodeJwtPayload(String token) {
        try {
            String[] chunks = token.split("\\.");
            if (chunks.length < 2) {
                throw new IllegalArgumentException("Invalid JWT token format");
            }
            
            Base64.Decoder decoder = Base64.getUrlDecoder();
            String payload = new String(decoder.decode(chunks[1]));
            // Fixed code
            return objectMapper.readValue(payload, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Error decoding JWT token", e);
        }
    }
    
    /**
     * Extract the account ID (subject) from the token payload
     */
    public String extractAccountId(String token) {
        Map<String, Object> claims = decodeJwtPayload(token);
        return (String) claims.get("sub");
    }
    
    /**
     * Extract role from the token payload
     */
    public String extractRole(String token) {
        Map<String, Object> claims = decodeJwtPayload(token);
        return (String) claims.get("role");
    }
    
    /**
     * Helper method to extract token from Authorization header
     */
    public String extractTokenFromHeader(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }
}