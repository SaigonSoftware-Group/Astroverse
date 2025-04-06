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
import jakarta.annotation.PostConstruct;

@Component
public class ContentToAccountEvent {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentToAccountEvent.class);
    
    @Value("${grpc.server.host:config-server}")
    private String grpcServerHost;
    
    @Value("${grpc.server.port:6565}")
    private int grpcServerPort; 

    @PostConstruct
    public void addRatingToAccount(String ratingId) {
        LOGGER.info("Adding rating to account on application startup");
        
        // Connect to gRPC server
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(grpcServerHost, grpcServerPort)
                .usePlaintext()
                .build();
        
        try {
           ContentToAccountServiceGrpc.ContentToAccountServiceBlockingStub stub = 
             ContentToAccountServiceGrpc.newBlockingStub(channel);
            
            LOGGER.info("Adding rating to account with ID: {}", ratingId);
            
            // Create the rating request
            RatingRequest request = RatingRequest.newBuilder()
                .setRatingId(ratingId)
                .build();
                
            // Make the gRPC call
            RatingResponse response = stub.addRatingToAccount(request);
            
            LOGGER.info("Rating add response: {}", response.getResponse());
            
        } catch (Exception e) {
            LOGGER.error("Failed to add rating to account", e);
        } finally {
            channel.shutdown();
        }
    }
}