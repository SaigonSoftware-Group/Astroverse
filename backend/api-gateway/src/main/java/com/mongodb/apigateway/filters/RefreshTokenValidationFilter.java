package com.mongodb.apigateway.filters;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.apigateway.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@Order(1) // Ensure it runs before security filters
public class RefreshTokenValidationFilter implements WebFilter {
    private static final Logger LOGGER = LoggerFactory.getLogger(RefreshTokenValidationFilter.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // Only process refresh token endpoints
        if (path.equals("/api/v1/account/auth/refreshAT")) {
            LOGGER.debug("Processing refresh token request");

            return exchange.getRequest()
                    .getBody()
                    .collectList()
                    .flatMap(bodyChunks -> {
                        // Consolidate request body chunks
                        StringBuilder bodyBuilder = new StringBuilder();
                        bodyChunks.forEach(chunk -> {
                            byte[] bytes = new byte[chunk.readableByteCount()];
                            chunk.read(bytes);
                            bodyBuilder.append(new String(bytes, StandardCharsets.UTF_8));
                        });

                        String body = bodyBuilder.toString();

                        try {
                            // Parse the request body
                            JsonNode requestBody = objectMapper.readTree(body);
                            String refreshToken = requestBody.path("refreshToken").asText();

                            if (refreshToken == null || refreshToken.isEmpty()) {
                                return returnError(exchange, "Refresh token is required", HttpStatus.BAD_REQUEST);
                            }

                            // Validate the refresh token
                            try {
                                Date expiredIn = JwtUtil.parseRTToken(refreshToken).getExpiration();

                                if (expiredIn.before(new Date())) {
                                    LOGGER.warn("Expired refresh token");
                                    return returnError(exchange, "Refresh token has expired", HttpStatus.UNAUTHORIZED);
                                }

                                // Use the helper method
                                return replayRequestWithBody(exchange, chain, body);
                            } catch (JwtException e) {
                                LOGGER.warn("Invalid refresh token: {}", e.getMessage());
                                if (e.getMessage().contains("expired")) {
                                    return returnError(exchange, "Refresh token has expired", HttpStatus.UNAUTHORIZED);
                                }
                                return returnError(exchange, "Invalid refresh token", HttpStatus.UNAUTHORIZED);
                            }
                        } catch (Exception e) {
                            LOGGER.error("Error parsing request body", e);
                            return returnError(exchange, "Invalid request format", HttpStatus.BAD_REQUEST);
                        }
                    });
        }

        // Not a refresh token endpoint, continue
        return chain.filter(exchange);
    }

    private Mono<Void> returnError(ServerWebExchange exchange, String message, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", status.value());
        errorResponse.put("responseCode", status.name());
        errorResponse.put("message", message);
        errorResponse.put("timestamp", LocalDateTime.now().toString());
        errorResponse.put("path", exchange.getRequest().getPath().value());

        try {
            String responseBody = objectMapper.writeValueAsString(errorResponse);
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            LOGGER.error("Error creating error response", e);
            return Mono.error(e);
        }
    }

    // Instead of trying to mutate the request body directly
    private Mono<Void> replayRequestWithBody(ServerWebExchange exchange, WebFilterChain chain, String body) {
        // Create a decorator that will replay the body
        ServerHttpRequestDecorator decorator = new ServerHttpRequestDecorator(exchange.getRequest()) {
            @Override
            public Flux<DataBuffer> getBody() {
                DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
                return Flux.just(buffer);
            }
        };

        // Create new exchange with the decorated request
        ServerWebExchange mutatedExchange = exchange.mutate().request(decorator).build();
        return chain.filter(mutatedExchange);
    }
}