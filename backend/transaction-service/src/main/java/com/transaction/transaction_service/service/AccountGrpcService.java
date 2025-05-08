package com.transaction.transaction_service.service;

import com.transaction.transaction_service.enums.VerifyType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.astro.shared.grpc.InfoServiceGrpc;
import com.astro.shared.grpc.TransactionServiceGrpc;
import com.transaction.transaction_service.grpc.client.AccountGrpcClient;

@Service
public class AccountGrpcService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccountGrpcService.class);

    @Autowired
    private InfoServiceGrpc.InfoServiceBlockingStub infoServiceStub;

    @Autowired
    private TransactionServiceGrpc.TransactionServiceBlockingStub transactionServiceStub;

    public Long getAccountBalance(String accountId) {
        LOGGER.info("Calling getAccountBalance for accountId: {}", accountId);
        return AccountGrpcClient.getAccountBalance(infoServiceStub, accountId);
    }

    public String getEncryptedShare(VerifyType verifyType, String accountId){
        LOGGER.info("Calling Account Service to get EncryptedShare");
        String encryptedShare = AccountGrpcClient.getEncryptedShare(infoServiceStub, verifyType, accountId);
        LOGGER.info("EncryptedShare: {}", encryptedShare);
        return encryptedShare;
    }

    public boolean deposit(String accountId, Long amount) {
        LOGGER.info("Calling deposit for accountId: {}, amount: {}", accountId, amount);
        return AccountGrpcClient.deposit(transactionServiceStub, accountId, amount);
    }

    public boolean withdraw(String accountId, Long amount) {
        LOGGER.info("Calling withdraw for accountId: {}, amount: {}", accountId, amount);
        return AccountGrpcClient.withdraw(transactionServiceStub, accountId, amount);
    }

    public boolean transfer(String fromAccountId, String toAccountId, Long amount, String productId) {
        LOGGER.info("Calling transfer from accountId: {} to accountId: {}, amount: {}", fromAccountId, toAccountId,
                amount);
        return AccountGrpcClient.transfer(transactionServiceStub, fromAccountId, toAccountId, amount, productId);
    }
}
