package com.mongodb.apigateway.grpc.server;

import net.devh.boot.grpc.server.service.GrpcService;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.astro.shared.grpc.TokensRequest;
import com.astro.shared.grpc.TokensResponse;
import com.astro.shared.grpc.AuthServiceGrpc.AuthServiceImplBase;
import com.mongodb.apigateway.utils.JwtUtil;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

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

        String accessToken = JwtUtil.generateAccessToken(accountId, roles);
        String refreshToken = JwtUtil.generateRefreshToken(accountId);

        long accessTokenExpiry = JwtUtil.getAccessTokenExpiryMillis();
        long refreshTokenExpiry = JwtUtil.getRefreshTokenExpiryMillis();

        TokensResponse response = TokensResponse.newBuilder()
                .setAccessToken(accessToken)
                .setRefreshToken(refreshToken)
                .setAccessTokenExpiry(accessTokenExpiry)
                .setRefreshTokenExpiry(refreshTokenExpiry)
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