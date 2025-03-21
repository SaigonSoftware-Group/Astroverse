package com.account.account_service.grpc.server;

import net.devh.boot.grpc.server.service.GrpcService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.astro.shared.grpc.AuthServiceGrpc.AuthServiceImplBase;
import com.astro.shared.grpc.VerifyAccessTokenRequest;
import com.astro.shared.grpc.VerifyAccessTokenResponse;
import com.account.account_service.utils.JwtUtil;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import io.jsonwebtoken.Claims;

@GrpcService
public class Server extends AuthServiceImplBase {

    @Autowired
    private static final Logger LOGGER = LoggerFactory.getLogger(Server.class);

    @Override
    public void verifyAccessToken(VerifyAccessTokenRequest request,
            StreamObserver<VerifyAccessTokenResponse> responseObserver) {
        LOGGER.info("Received request to verify access token: " + request.getAccessToken());
        boolean isValid = false;
        String sub = null;
        List<String> roles = new ArrayList<>();
        long expiration = 0;

        try {
            Claims claims = JwtUtil.parseToken(request.getAccessToken());
            LOGGER.info(claims.toString());
            sub = claims.getSubject();
            List<?> rawRoles = claims.get("roles", List.class);
            if (rawRoles != null) {
                for (Object role : rawRoles) {
                    if (role instanceof String) {
                        roles.add((String) role);
                    }
                }
            }
            expiration = claims.getExpiration().getTime();
            isValid = true;
        } catch (Exception e) {
            LOGGER.warn("Invalid token: " + e.getMessage());
        }

        VerifyAccessTokenResponse response = VerifyAccessTokenResponse.newBuilder()
                .setValid(isValid)
                .setAccountId(sub != null ? sub : "")
                .addAllRoleName(roles != null ? roles : Collections.emptyList())
                .setExp(expiration)
                .build();
        try {
            LOGGER.info("Sending response:\n " + response.toString());
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            LOGGER.error("Error processing request", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Internal error: " + e.getMessage())
                    .asRuntimeException());
        }
    }

}