package com.content.content_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;
import com.astro.shared.grpc.ContentToAccountServiceGrpc;

@Configuration
public class GrpcClientConfiguration {
    
    @Value("${grpc.server.host:config-server}")
    private String grpcServerHost;
    
    @Value("${grpc.server.port:6565}")
    private int grpcServerPort;

    @Value("${grpc.server.host:account-service}")
    private String grpcAccountServerHost;
    
    @Value("${grpc.server.port:6565}")
    private int grpcAccountServerPort;

    @Bean
    public ManagedChannel managedChannel() {
        return ManagedChannelBuilder.forAddress(grpcServerHost, grpcServerPort)
                .usePlaintext()
                .build();
    }
    
    @Bean
    public SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub sequenceGeneratorServiceStub(
            ManagedChannel managedChannel) {
        return SequenceGeneratorServiceGrpc.newBlockingStub(managedChannel);
    }

    @Bean
    public ManagedChannel managedAccountChannel() {
        return ManagedChannelBuilder.forAddress(grpcAccountServerHost, grpcAccountServerPort)
                .usePlaintext()
                .build();
    }
    @Bean
    public ContentToAccountServiceGrpc.ContentToAccountServiceBlockingStub contentToAccountServiceStub(
            ManagedChannel managedAccountChannel) {
        return ContentToAccountServiceGrpc.newBlockingStub(managedAccountChannel);
    }
}