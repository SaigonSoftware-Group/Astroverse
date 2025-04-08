package com.transaction.transaction_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import com.astro.shared.grpc.InfoServiceGrpc;
import com.transaction.transaction_service.grpc.client.AccountProtoClient;

@Service
public class AccountGrpcService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccountGrpcService.class);

    @Autowired
    private InfoServiceGrpc.InfoServiceBlockingStub infoServiceStub;

    public Pair<Integer, Integer> getAccountBalance(String accountId) {
        LOGGER.info("Calling getAccountBalance for accountId: {}", accountId);
        return AccountProtoClient.getAccountBalance(infoServiceStub, accountId);
    }
}
