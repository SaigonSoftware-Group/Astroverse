package com.account.account_service.grpc.server;

import com.astro.shared.grpc.ContentToAccountServiceGrpc;
import com.astro.shared.grpc.RatingRequest;
import com.astro.shared.grpc.RatingResponse;
import com.account.account_service.services.ContentToAccountService;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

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
}