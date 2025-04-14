package com.content.content_service.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.astro.shared.grpc.ContentToAccountServiceGrpc;
import com.astro.shared.grpc.RatingRequest;
import com.astro.shared.grpc.RatingResponse;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

@Component
public class ContentToAccountEvent {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentToAccountEvent.class);
    
    @Value("${grpc.server.host:account-service}")
    private String grpcServerHost;
    
    @Value("${grpc.server.port:6565}")
    private int grpcServerPort; 

    public boolean addRatingToAccount(String accountId, String ratingId) {
        LOGGER.info("Adding rating to account: accountId={}, ratingId={}", accountId, ratingId);
        
        // Connect to gRPC server
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(grpcServerHost, grpcServerPort)
                .usePlaintext()
                .build();
        
        try {
           ContentToAccountServiceGrpc.ContentToAccountServiceBlockingStub stub = 
             ContentToAccountServiceGrpc.newBlockingStub(channel);
            
            // Create the rating request with both accountId and ratingId
            RatingRequest request = RatingRequest.newBuilder()
                .setAccountId(accountId)
                .setRatingId(ratingId)
                .build();
                
            // Make the gRPC call
            RatingResponse response = stub.addRatingToAccount(request);
            
            LOGGER.info("Rating add response: {}", response.getResponse());
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to add rating to account", e);
            return false;
        } finally {
            channel.shutdown();
        }
    }
    
    public boolean deleteRatingFromAccount(String accountId, String ratingId) {
        LOGGER.info("Deleting rating from account: accountId={}, ratingId={}", accountId, ratingId);
        
        // Connect to gRPC server
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(grpcServerHost, grpcServerPort)
                .usePlaintext()
                .build();
        
        try {
            ContentToAccountServiceGrpc.ContentToAccountServiceBlockingStub stub = 
             ContentToAccountServiceGrpc.newBlockingStub(channel);
            
            // Create the rating request with both accountId and ratingId
            RatingRequest request = RatingRequest.newBuilder()
                .setAccountId(accountId)
                .setRatingId(ratingId)
                .build();
                
            // Make the gRPC call
            RatingResponse response = stub.deleteRatingFromAccount(request);
            
            LOGGER.info("Rating delete response: {}", response.getResponse());
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to delete rating from account", e);
            return false;
        } finally {
            channel.shutdown();
        }
    }
}