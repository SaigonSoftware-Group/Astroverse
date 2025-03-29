package com.account.account_service.grpc.client;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.astro.shared.grpc.AuthServiceGrpc;
import com.astro.shared.grpc.TokensRequest;
import com.astro.shared.grpc.TokensResponse;
import com.astro.shared.grpc.RegainRequest;

public class JwtGeneratorClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(JwtGeneratorClient.class);

    public static TokensResponse generateTokens(AuthServiceGrpc.AuthServiceBlockingStub stub,
            String accountId, List<String> roleNameList) {
        LOGGER.info("Generating tokens for account: {}", accountId);

        final TokensRequest request = TokensRequest.newBuilder().setAccountId(accountId).addAllRoles(roleNameList).build();
        final TokensResponse response = stub.generateTokens(request);
        return response;
    }

    public static TokensResponse regainTokens(AuthServiceGrpc.AuthServiceBlockingStub stub, String refreshToken, List<String> roleNameList) {
        LOGGER.info("Regaining tokens with old token: {}", refreshToken);

        final RegainRequest request = RegainRequest.newBuilder().setOldRefreshToken(refreshToken).addAllRoles(roleNameList).build();

        final TokensResponse response = stub.regainTokens(request);
        return response;
    }

}
