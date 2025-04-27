package com.account.account_service.grpc.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.account.account_service.services.AccountService;
import com.astro.shared.grpc.DepositRequest;
import com.astro.shared.grpc.DepositResponse;
import com.astro.shared.grpc.TransferRequest;
import com.astro.shared.grpc.TransferResponse;
import com.astro.shared.grpc.WithdrawRequest;
import com.astro.shared.grpc.WithdrawResponse;
import com.astro.shared.grpc.TransactionServiceGrpc.TransactionServiceImplBase;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class TransactionServiceServer extends TransactionServiceImplBase {
    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionServiceServer.class);

    @Autowired
    private AccountService accountService;

    @Override
    public void deposit(DepositRequest request,
            StreamObserver<DepositResponse> responseObserver) {
        LOGGER.info("Received deposit request: {}", request);
        try {
            // Simulate deposit operation
            accountService.modifyBalance(request.getAccountId(), request.getAmount(), Integer.class);
            DepositResponse response = DepositResponse.newBuilder().setStatus(true).build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            LOGGER.error("Error processing deposit", e);
            responseObserver.onError(Status.INTERNAL.withDescription("Failed to process deposit").asRuntimeException());
        }
    }

    @Override
    public void transfer(TransferRequest request,
            StreamObserver<TransferResponse> responseObserver) {
        LOGGER.info("Received transfer request: {}", request);
        try {
            boolean addStatus = false;

            if (request.getProductId().contains("PREMIUM")) {
                LOGGER.info("UPDATE PREMIUM STATE");
                addStatus = accountService.updatePremiumState(request.getFromAccountId(), true);
            } else {
                LOGGER.info("UPDATE BOUGHTLIST");
                addStatus = accountService.addBoughtChapter(request.getFromAccountId(), request.getProductId());
            }

            if (!addStatus) {
                TransferResponse response = TransferResponse.newBuilder().setStatus(false).build();
                responseObserver.onNext(response);
                responseObserver.onCompleted();
                return;
            }

            // what if one over 2 fail, have to return back tu previous condition
            accountService.modifyBalance(request.getFromAccountId(), -request.getAmount(), Integer.class);
            accountService.modifyBalance(request.getToAccountId(), request.getAmount(), Integer.class);
            TransferResponse response = TransferResponse.newBuilder().setStatus(true).build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            LOGGER.error("Error processing transfer", e);
            responseObserver
                    .onError(Status.INTERNAL.withDescription("Failed to process transfer").asRuntimeException());
        }
    }

    @Override
    public void withdraw(WithdrawRequest request,
            StreamObserver<WithdrawResponse> responseObserver) {
        LOGGER.info("Received withdraw request: {}", request);
        try {
            accountService.modifyBalance(request.getAccountId(), -request.getAmount(), Integer.class);
            WithdrawResponse response = WithdrawResponse.newBuilder().setStatus(true).build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            LOGGER.error("Error processing withdraw", e);
            responseObserver
                    .onError(Status.INTERNAL.withDescription("Failed to process withdrawal").asRuntimeException());
        }
    }
}