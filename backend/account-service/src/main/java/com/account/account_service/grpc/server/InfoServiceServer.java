package com.account.account_service.grpc.server;

import com.astro.shared.grpc.EncryptedShareRequest;
import com.astro.shared.grpc.EncryptedShareResponse;
import net.devh.boot.grpc.server.service.GrpcService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.account.account_service.dtos.grpc.AccountBalanceDTO;
import com.account.account_service.services.AccountService;
import com.astro.shared.grpc.AccountBalanceRequest;
import com.astro.shared.grpc.AccountBalanceResponse;
import com.astro.shared.grpc.InfoServiceGrpc.InfoServiceImplBase;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

@GrpcService
public class InfoServiceServer extends InfoServiceImplBase {

    @Autowired
    private static final Logger LOGGER = LoggerFactory.getLogger(InfoServiceServer.class);

    @Autowired
    private AccountService accountService;

    @Override
    public void getEncryptedShare(EncryptedShareRequest request, StreamObserver<EncryptedShareResponse> responseObserver){
        LOGGER.info("Received request for encryptedShare: {}", request);
        try {
            String encryptedShare = accountService.getEncryptedShare(request.getVerifyType(), request.getAccountId());
            EncryptedShareResponse response = EncryptedShareResponse.newBuilder().setEncryptedShare(encryptedShare).build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver
                    .onError(Status.INTERNAL.withDescription("Failed to fetch account balance").asRuntimeException());
        }
    }

    @Override
    public void getAccountBalance(AccountBalanceRequest request,
            StreamObserver<AccountBalanceResponse> responseObserver) {
        LOGGER.info("Received request for account balance: {}", request.getAccountId());
        try {
            // Fetch account balance
            AccountBalanceDTO accountBalance = accountService.findOneByAccountId(request.getAccountId(), AccountBalanceDTO.class);
            int balance = accountBalance.getBalance();
            
            AccountBalanceResponse response = AccountBalanceResponse.newBuilder()
                    .setBalance(balance)
                    .setStatus(true)
                    .build();
            
            LOGGER.info("✅ Account balance for accountId {}: {}", request.getAccountId(), balance);
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            LOGGER.warn("⚠️ Error fetching account balance for {}: {}", request.getAccountId(), e.getMessage());
            
            // Handle different types of errors gracefully
            if (e.getMessage() != null && 
                (e.getMessage().contains("No account found") || 
                 e.getMessage().contains("not found") ||
                 e.getMessage().contains("Account not found"))) {
                 
                LOGGER.info("Account {} not found, returning balance -1", request.getAccountId());
                AccountBalanceResponse response = AccountBalanceResponse.newBuilder()
                        .setBalance(-1)
                        .setStatus(false)
                        .build();
                responseObserver.onNext(response);
                responseObserver.onCompleted();
                return;
            }
            
            // For other errors, also return graceful response instead of throwing
            LOGGER.error("Unexpected error for account {}, returning balance -1", request.getAccountId());
            AccountBalanceResponse response = AccountBalanceResponse.newBuilder()
                    .setBalance(-1)
                    .setStatus(false)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
}