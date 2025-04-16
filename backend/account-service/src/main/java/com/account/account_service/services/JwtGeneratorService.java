package com.account.account_service.services;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.account.account_service.dtos.response.AccountLoginResDTO;
import com.account.account_service.grpc.client.JwtGeneratorClient;
import com.astro.shared.grpc.AuthServiceGrpc;
import com.astro.shared.grpc.TokensResponse;

@Service
public class JwtGeneratorService {
    private static final Logger LOGGER = LoggerFactory.getLogger(JwtGeneratorService.class);

    @Autowired
    private AuthServiceGrpc.AuthServiceBlockingStub authServiceStub;

    public AccountLoginResDTO generateTokens(String accountId, List<String> roleNameList) {
        LOGGER.info("Generating tokens for account: {}", accountId);
        TokensResponse tokensResponse = JwtGeneratorClient.generateTokens(authServiceStub, accountId, roleNameList);

        return AccountLoginResDTO.builder()
                .accountId(accountId)
                .accessToken(tokensResponse.getAccessToken())
                .refreshToken(tokensResponse.getRefreshToken())
                .accessTokenExpiry(new Date(tokensResponse.getAccessTokenExpiry()))
                .refreshTokenExpiry(new Date(tokensResponse.getRefreshTokenExpiry()))
                .build();
    }

    public AccountLoginResDTO regainTokens(String refreshToken, List<String> roleNameList) {
        LOGGER.info("Regaining tokens with old RT: {}", refreshToken);
        TokensResponse tokensResponse = JwtGeneratorClient.regainTokens(authServiceStub,refreshToken, roleNameList);

        return AccountLoginResDTO.builder()
                .accessToken(tokensResponse.getAccessToken())
                .refreshToken(tokensResponse.getRefreshToken())
                .accessTokenExpiry(new Date(tokensResponse.getAccessTokenExpiry()))
                .refreshTokenExpiry(new Date(tokensResponse.getRefreshTokenExpiry()))
                .build();
    }

}