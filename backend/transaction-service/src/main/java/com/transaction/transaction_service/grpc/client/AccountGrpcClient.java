package com.transaction.transaction_service.grpc.client;

import com.astro.shared.grpc.*;
import com.transaction.transaction_service.enums.VerifyType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AccountGrpcClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccountGrpcClient.class);

    public static String getEncryptedShare(InfoServiceGrpc.InfoServiceBlockingStub stub, VerifyType verifyType, String accountId){
        LOGGER.info("Calling getEncryptedShare for accountId: {}", accountId);
        final EncryptedShareRequest request = EncryptedShareRequest.newBuilder().setAccountId(accountId).setVerifyType(verifyType.name()).build();
        final EncryptedShareResponse response = stub.getEncryptedShare(request);
        return response.getEncryptedShare();
    }

    public static Long getAccountBalance(InfoServiceGrpc.InfoServiceBlockingStub stub,
            String accountId) {
        LOGGER.info("Calling getAccountBalance for accountId: {}", accountId);

        final AccountBalanceRequest request = AccountBalanceRequest.newBuilder().setAccountId(accountId).build();
        final AccountBalanceResponse response = stub.getAccountBalance(request);

        if (response.getStatus()) {
            LOGGER.info("Account balance for accountId {}", accountId);
            return Long.valueOf(response.getBalance());
        } else {
            LOGGER.error("Failed to get account balance for accountId {}, because no account exist", accountId);
            return -1L;
        }
    }

    public static boolean deposit(TransactionServiceGrpc.TransactionServiceBlockingStub stub, String accountId,
            Long amount) {
        LOGGER.info("Calling deposit for accountId: {}, amount: {}", accountId, amount);

        final DepositRequest request = DepositRequest.newBuilder().setAccountId(accountId)
                .setAmount(Math.toIntExact(amount)).build();
        final DepositResponse response = stub.deposit(request);
        if (!response.getStatus()) {
            LOGGER.error("Failed to deposit for accountId: {}, amount: {}", accountId, amount);
            return false;
        }
        LOGGER.info("Deposit successful for accountId: {}, amount: {}", accountId, amount);

        return true;
    }

    public static boolean withdraw(TransactionServiceGrpc.TransactionServiceBlockingStub stub, String accountId,
            Long amount) {
        LOGGER.info("Calling withdraw for accountId: {}, amount: {}", accountId, amount);

        final WithdrawRequest request = WithdrawRequest.newBuilder().setAccountId(accountId)
                .setAmount(Math.toIntExact(amount)).build();
        final WithdrawResponse response = stub.withdraw(request);
        if (!response.getStatus()) {
            LOGGER.error("Failed to withdraw for accountId: {}, amount: {}", accountId, amount);
            return false;
        }
        LOGGER.info("Withdraw successful for accountId: {}, amount: {}", accountId, amount);

        return true;
    }

    public static boolean transfer(TransactionServiceGrpc.TransactionServiceBlockingStub stub, String fromAccountId,
            String toAccountId, Long amount, String productId) {
        LOGGER.info("Calling transfer from accountId: {} to accountId: {}, amount: {}, productId: {}", fromAccountId, toAccountId,
                amount, productId);

        final TransferRequest request = TransferRequest.newBuilder()
                .setFromAccountId(fromAccountId)
                .setToAccountId(toAccountId)
                .setProductId(productId)
                .setAmount(Math.toIntExact(amount))
                .build();
        final TransferResponse response = stub.transfer(request);

        if (!response.getStatus()) {
            LOGGER.error("Failed to transfer from accountId: {} to accountId: {}, amount: {}", fromAccountId,
                    toAccountId, amount);
            return false;
        }
        LOGGER.info("Transfer successful from accountId: {} to accountId: {}, amount: {}", fromAccountId, toAccountId,
                amount);
        return true;
    }
}
