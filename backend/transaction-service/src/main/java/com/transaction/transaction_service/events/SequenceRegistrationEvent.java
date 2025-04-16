package com.transaction.transaction_service.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;
import com.transaction.transaction_service.grpc.client.SequenceGeneratorClient;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import javax.annotation.PostConstruct;

@Component
public class SequenceRegistrationEvent {
    private static final Logger LOGGER = LoggerFactory.getLogger(SequenceRegistrationEvent.class);
    
    @Value("${grpc.server.host:config-server}")
    private String grpcServerHost;
    
    @Value("${grpc.server.port:6565}")
    private int grpcServerPort;
    
    @PostConstruct
    public void registerSequences() {
        LOGGER.info("Starting sequence registration on application startup");
        
        // Connect to gRPC server
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(grpcServerHost, grpcServerPort)
                .usePlaintext()
                .build();
        
        try {
            SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub stub = 
                SequenceGeneratorServiceGrpc.newBlockingStub(channel);
            
            // Register account service sequences
            LOGGER.info("Registering account service sequences");
            SequenceGeneratorClient.registerSequence(stub, "transaction", "TRA", 7);
            
        } catch (Exception e) {
            LOGGER.error("Failed to register sequences", e);
        } finally {
            channel.shutdown();
        }
    }
}