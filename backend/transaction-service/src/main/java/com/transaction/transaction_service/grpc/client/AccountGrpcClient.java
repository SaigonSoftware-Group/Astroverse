package com.transaction.transaction_service.grpc.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.astro.shared.grpc.AccountBalanceRequest;
import com.astro.shared.grpc.AccountBalanceResponse;
import com.astro.shared.grpc.DepositRequest;
import com.astro.shared.grpc.DepositResponse;
import com.astro.shared.grpc.InfoServiceGrpc;
import com.astro.shared.grpc.TransactionServiceGrpc;
import com.astro.shared.grpc.TransferRequest;
import com.astro.shared.grpc.TransferResponse;
import com.astro.shared.grpc.WithdrawRequest;
import com.astro.shared.grpc.WithdrawResponse;
import com.transaction.transaction_service.service.AccountGrpcService;

public class AccountGrpcClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(AccountGrpcClient.class);

    public static Long getAccountBalance(InfoServiceGrpc.InfoServiceBlockingStub stub,
            String accountId) {
        LOGGER.info("Calling getAccountBalance for accountId: {}", accountId);

        final AccountBalanceRequest request = AccountBalanceRequest.newBuilder().setAccountId(accountId).build();
        final AccountBalanceResponse response = stub.getAccountBalance(request);

        if (response.getStatus()) {
            LOGGER.info("Account balance for accountId {}", accountId);
            return Long.valueOf(accountId, 0);
        } else {
            LOGGER.error("Failed to get account balance for accountId {}, because no account exist", accountId);
            return 0L;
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
            String toAccountId, Long amount) {
        LOGGER.info("Calling transfer from accountId: {} to accountId: {}, amount: {}", fromAccountId, toAccountId,
                amount);

        final TransferRequest request = TransferRequest.newBuilder()
                .setFromAccountId(fromAccountId)
                .setToAccountId(toAccountId)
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
