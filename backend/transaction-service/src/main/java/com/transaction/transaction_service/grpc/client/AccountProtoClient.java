package com.transaction.transaction_service.grpc.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.util.Pair;

import com.astro.shared.grpc.AccountBalanceRequest;
import com.astro.shared.grpc.AccountBalanceResponse;
import com.astro.shared.grpc.InfoServiceGrpc;

public class AccountProtoClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccountProtoClient.class);

    public static Pair<Integer, Integer> getAccountBalance(InfoServiceGrpc.InfoServiceBlockingStub stub,
            String accountId) {
        LOGGER.info("Calling getAccountBalance for accountId: {}", accountId);

        final AccountBalanceRequest request = AccountBalanceRequest.newBuilder().setAccountId(accountId).build();
        final AccountBalanceResponse response = stub.getAccountBalance(request);

        if (response.getStatus()) {
            LOGGER.info("Account balance for accountId {}", accountId);
            return Pair.of(response.getMeteorBalance(), response.getMoleculeBalance());
        } else {
            LOGGER.error("Failed to get account balance for accountId {}, because no account exist", accountId);
            return Pair.of(0, 0);
        }
    }
}
