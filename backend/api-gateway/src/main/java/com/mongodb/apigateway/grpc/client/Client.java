package com.mongodb.apigateway.grpc.client;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.astro.shared.grpc.AuthServiceGrpc;
import com.astro.shared.grpc.LoginRequest;
import com.astro.shared.grpc.LoginResponse;
import com.astro.shared.grpc.RegisterRequest;
import com.astro.shared.grpc.RegisterResponse;
import com.mongodb.apigateway.dtos.request.RegisterReqDTO;
import com.mongodb.apigateway.utils.JwtUtil;
import com.netflix.discovery.shared.Pair;

public class Client {
    private static final Logger LOGGER = LoggerFactory.getLogger(Client.class);

    public static Pair<String, String> login(AuthServiceGrpc.AuthServiceBlockingStub stub, String username,
            String password) {
        LOGGER.info("Verifying login info for username: " + username + " and password: " + password);
        final LoginRequest request = LoginRequest.newBuilder().setUsername(username).setPassword(password).build();
        final LoginResponse response = stub.login(request);
        if (response.getSuccess()) {
            String accountId = response.getAccountId();
            List<String> roleNameList = response.getRoleNameList();
            return new Pair<String, String>(JwtUtil.generateAccessToken(accountId, roleNameList),
                    JwtUtil.generateRefreshToken(accountId));
        }
        return null;
    }

    public static RegisterResponse register(AuthServiceGrpc.AuthServiceBlockingStub stub, RegisterReqDTO accountDTO) {
        LOGGER.info("Creating new account with username: " + accountDTO.getUsername());
        final RegisterRequest request = RegisterRequest.newBuilder()
                .setUsername(accountDTO.getUsername())
                .setEmail(accountDTO.getEmail())
                .setPassword(accountDTO.getPassword())
                .setAlias(accountDTO.getAlias())
                .addAllRoleId(accountDTO.getRoleIdList())
                .build();
        final RegisterResponse response = stub.register(request);
        return response;
    }

}
