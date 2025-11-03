package com.account.account_service.grpc.server;

import com.astro.shared.grpc.AccountInfoRequests;
import com.astro.shared.grpc.AccountInfoResponse;
import com.astro.shared.grpc.AccountInfoResponses;
import com.astro.shared.grpc.ContentToAccountServiceGrpc;
import com.astro.shared.grpc.RatingRequest;
import com.astro.shared.grpc.RatingResponse;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.services.ContentToAccountService;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@GrpcService
public class ContentToAccountServiceImpl extends ContentToAccountServiceGrpc.ContentToAccountServiceImplBase {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentToAccountServiceImpl.class);
    
    @Autowired
    private ContentToAccountService contentToAccountService;
    
    @Override
    public void addRatingToAccount(RatingRequest request, StreamObserver<RatingResponse> responseObserver) {
        LOGGER.info("Received request to add rating with ID: {}", request.getRatingId());
        
        try {
            // Call your account service to add the rating
            boolean success = contentToAccountService.addRatingToAccount(request.getAccountId(),request.getRatingId());
            
            // Build response
            RatingResponse response;
            if (success) {
                response = RatingResponse.newBuilder()
                    .setResponse("Rating added successfully")
                    .build();
            } else {
                response = RatingResponse.newBuilder()
                    .setResponse("Failed to add rating")
                    .build();
            }
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            LOGGER.error("Error while adding rating to account", e);
            RatingResponse errorResponse = RatingResponse.newBuilder()
                .setResponse("Error: " + e.getMessage())
                .build();
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
    
    @Override
    public void deleteRatingFromAccount(RatingRequest request, StreamObserver<RatingResponse> responseObserver) {
        LOGGER.info("Received request to delete rating with ID: {}", request.getRatingId());
        
        try {
            // Call your account service to delete the rating
            boolean success = contentToAccountService.deleteRatingFromAccount(request.getAccountId(),request.getRatingId());
            
            // Build response
            RatingResponse response;
            if (success) {
                response = RatingResponse.newBuilder()
                    .setResponse("Rating deleted successfully")
                    .build();
            } else {
                response = RatingResponse.newBuilder()
                    .setResponse("Failed to delete rating")
                    .build();
            }
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            LOGGER.error("Error while deleting rating from account", e);
            RatingResponse errorResponse = RatingResponse.newBuilder()
                .setResponse("Error: " + e.getMessage())
                .build();
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
    @Override
    public void getAccountsInfo(AccountInfoRequests request, StreamObserver<AccountInfoResponses> responseObserver) {
        LOGGER.info("Received getAccountsInfo request for {} accounts", request.getAccountIdCount());
        
        List<String> accountIds = request.getAccountIdList();
        LOGGER.info("Account IDs: {}", accountIds);
        List<AccountEntity> accounts = contentToAccountService.getAccountInfos(accountIds);
        LOGGER.info("Fetched {} accounts from the database", accounts);
        // Create a map for quick lookup of accounts by ID
        Map<String, AccountEntity> accountMap = new HashMap<>();
        for (AccountEntity account : accounts) {
            accountMap.put(account.getAccountId(), account);
        }
        
        // Build the response with account information
        AccountInfoResponses.Builder responsesBuilder = AccountInfoResponses.newBuilder();
        
        for (String accountId : accountIds) {
            AccountInfoResponse.Builder accountInfoBuilder = AccountInfoResponse.newBuilder()
                    .setAccountId(accountId);
            
            // If we found the account, add its details
            if (accountMap.containsKey(accountId)) {
                AccountEntity account = accountMap.get(accountId);
                accountInfoBuilder.setAccountName(account.getUsername())
                        .setAccountAlias(account.getAlias() != null ? account.getAlias() : "")
                        .setAccountAvatar(account.getBasicInfo().getAvatarPath() != null ? account.getBasicInfo().getAvatarPath() : "");
            } else {
                // If account not found, set default values
                accountInfoBuilder.setAccountName("Unknown User")
                        .setAccountAlias("")
                        .setAccountAvatar("");
                        LOGGER.warn("Account not found for ID: {}", accountId);
            }
            
            responsesBuilder.addAccountInfo(accountInfoBuilder.build());
        }
        
        // Send the response
        responseObserver.onNext(responsesBuilder.build());
        responseObserver.onCompleted();
        
        LOGGER.info("Successfully processed getAccountsInfo request for {} accounts", accountIds.size());
    }

}