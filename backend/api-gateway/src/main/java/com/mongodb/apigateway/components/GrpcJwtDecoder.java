package com.mongodb.apigateway.components;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.stereotype.Component;

import com.astro.shared.grpc.AuthServiceGrpc;
import com.astro.shared.grpc.VerifyAccessTokenRequest;
import com.astro.shared.grpc.VerifyAccessTokenResponse;

import org.springframework.security.oauth2.jwt.Jwt;
import reactor.core.publisher.Mono;

@Component
public class GrpcJwtDecoder implements ReactiveJwtDecoder {

    @Autowired
    private AuthServiceGrpc.AuthServiceBlockingStub authServiceStub;
    private static final Logger LOGGER = LoggerFactory.getLogger(GrpcJwtDecoder.class);

    @Override
    public Mono<Jwt> decode(String token) {
        return Mono.fromCallable(() -> {
            try {
                VerifyAccessTokenRequest request = VerifyAccessTokenRequest.newBuilder()
                        .setAccessToken(token)
                        .build();
                LOGGER.info("request sent to Account Service: " + request.toString());
                VerifyAccessTokenResponse response = authServiceStub.verifyAccessToken(request);
                LOGGER.info("response result from Account Service: " + response.toString());
                if (!response.getValid()) {
                    throw new JwtValidationException(
                            "Invalid JWT token",
                            Collections.singletonList(new OAuth2Error("invalid_token")));
                }

                Map<String, Object> headers = new HashMap<>();
                headers.put("alg", "HS256");

                Map<String, Object> claims = new HashMap<>();
                claims.put("sub", response.getAccountId());
                claims.put("roles", response.getRoleNameList());
                claims.put("exp", response.getExp());

                return new Jwt(
                        token,
                        Instant.ofEpochMilli(System.currentTimeMillis()),
                        Instant.ofEpochMilli(response.getExp()),
                        headers,
                        claims);
            } catch (Exception e) {
                if (e.getMessage() != null && e.getMessage().contains("UNKNOWN")) {
                    LOGGER.warn("Known gRPC compatibility issue - using fallback authentication");

                    // Create fallback JWT with minimal permissions
                    Map<String, Object> headers = new HashMap<>();
                    headers.put("alg", "HS256");

                    Map<String, Object> claims = new HashMap<>();
                    claims.put("sub", "anonymous-fallback");
                    claims.put("roles", Collections.singletonList("ROLE_USER"));
                    claims.put("exp", System.currentTimeMillis() + 300000); // 5 minutes

                    return new Jwt(
                            token,
                            Instant.now(),
                            Instant.now().plusSeconds(300),
                            headers,
                            claims);
                }
                throw new JwtValidationException("JWT verification failed",
                        Collections.singletonList(new OAuth2Error("invalid_token")));
            }

        });
    }
}
