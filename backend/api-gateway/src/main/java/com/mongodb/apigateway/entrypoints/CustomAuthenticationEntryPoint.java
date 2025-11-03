package com.mongodb.apigateway.entrypoints;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.InvalidClaimException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import com.fasterxml.jackson.databind.ObjectMapper;

import reactor.core.publisher.Mono;

@Component
public class CustomAuthenticationEntryPoint implements ServerAuthenticationEntryPoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomAuthenticationEntryPoint.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException ex) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        // Determine specific error type and message
        String errorCode = "UNAUTHORIZED";
        String errorMessage = "Authentication failed";

        LOGGER.debug("Handling authentication exception with message: {}", ex.getMessage());

        if (ex != null) {
            LOGGER.debug("Authentication exception: {}", ex.getClass().getName(), ex.getClass().getSimpleName());

            // Handle specific JWT exceptions with customized messages
            if (ex.getCause() instanceof JwtException) {
                errorMessage = getJwtErrorMessage(ex);
            } else if (ex instanceof InvalidBearerTokenException && ex.getMessage() != null &&
                    ex.getMessage().contains("expired")) {
                errorCode = "TOKEN_EXPIRED";
                errorMessage = "Access token has expired";
            } else if (ex instanceof InvalidBearerTokenException) {
                errorCode = "INVALID_TOKEN";
                errorMessage = "Invalid access token";
            } else if (ex.getMessage() != null) {
                errorMessage = ex.getMessage();
            }
        }

        LOGGER.debug("Returning authentication error: {} - {}", errorCode, errorMessage);

        // Create response structure matching ApiResponse
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", 401);
        errorResponse.put("responseCode", errorCode);
        errorResponse.put("message", errorMessage);
        errorResponse.put("payload", null);
        errorResponse.put("timestamp", Instant.now().toEpochMilli());
        errorResponse.put("path", exchange.getRequest().getPath().value());

        try {
            String responseBody = objectMapper.writeValueAsString(errorResponse);
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e) {
            LOGGER.error("Error generating error response", e);
            return Mono.error(e);
        }
    }

    /**
     * Extract a user-friendly error message from JWT exceptions
     */
    private String getJwtErrorMessage(AuthenticationException ex) {
        Throwable cause = ex.getCause();
        String message = ex.getMessage();

        LOGGER.debug("JWT exception message: {}", message);

        if (cause instanceof ExpiredJwtException) {
            return "Access token has expired";
        } else if (cause instanceof SignatureException) {
            return "Invalid token signature";
        } else if (cause instanceof MalformedJwtException) {
            return "Malformed token";
        } else if (cause instanceof InvalidClaimException) {
            return "Invalid token claim: " + cause.getMessage();
        } else if (cause instanceof JwtException) {
            return cause.getMessage();
        } else if (message != null && message.contains("expired")) {
            return "Access token has expired";
        } else if (message != null && message.contains("Invalid")) {
            return "Invalid access token";
        }

        return message != null ? message : "Authentication failed";
    }
}