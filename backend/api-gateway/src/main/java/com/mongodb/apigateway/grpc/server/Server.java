package com.mongodb.apigateway.grpc.server;

import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.astro.shared.grpc.RegainRequest;
import com.astro.shared.grpc.TokensRequest;
import com.astro.shared.grpc.TokensResponse;
import com.astro.shared.grpc.AuthServiceGrpc.AuthServiceImplBase;
import com.mongodb.apigateway.utils.JwtUtil;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import io.jsonwebtoken.Claims;

@GrpcService
public class Server extends AuthServiceImplBase {

    @Autowired
    private static final Logger LOGGER = LoggerFactory.getLogger(Server.class);

    @Override
    public void generateTokens(TokensRequest request,
            StreamObserver<TokensResponse> responseObserver) {

        LOGGER.info("Received request:\n " + request.toString());

        String accountId = request.getAccountId();
        List<String> roles = request.getRolesList();

        long NOW = System.currentTimeMillis();

        String accessToken = JwtUtil.generateAccessToken(accountId, roles, NOW);
        String refreshToken = JwtUtil.generateRefreshToken(accountId, NOW);

        TokensResponse response = TokensResponse.newBuilder()
                .setAccessToken(accessToken)
                .setRefreshToken(refreshToken)
                .setAccessTokenExpiry(NOW + JwtUtil.getAccessTokenValidityMillis())
                .setRefreshTokenExpiry(NOW + JwtUtil.getRefreshTokenValidityMillis())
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

    public void regainTokens(RegainRequest req, StreamObserver<TokensResponse> responseObserver) {
        LOGGER.info("Received request:\n " + req.toString());

        String refreshToken = req.getOldRefreshToken();
        List<String> roles = req.getRolesList();

        String accountId = JwtUtil.parseRTToken(refreshToken).getSubject();
        Long oldRefreshTokenExpiry = JwtUtil.parseRTToken(refreshToken).getExpiration().getTime();

        long NOW = System.currentTimeMillis();

        String newRefreshToken = JwtUtil.generateRefreshToken(accountId, NOW);
        String newAccessToken = JwtUtil.generateAccessToken(accountId, roles, NOW);

        TokensResponse response = TokensResponse.newBuilder()
                .setAccessToken(newAccessToken)
                .setRefreshToken(newRefreshToken)
                .setAccessTokenExpiry(NOW + JwtUtil.getAccessTokenValidityMillis())
                .setRefreshTokenExpiry(oldRefreshTokenExpiry)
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