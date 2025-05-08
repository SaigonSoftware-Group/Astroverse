package com.mongodb.apigateway.config;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import com.astro.shared.grpc.AuthServiceGrpc;
import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;
import com.mongodb.apigateway.interceptors.ClientHeaderInterceptor;
import com.mongodb.apigateway.interceptors.HeaderDebugInterceptor;


@Configuration
public class GrpcClientConfiguration {

    @Value("${grpc.server.host:account-service}")
    private String grpcServerHost;

    @Value("${grpc.server.port:6565}")
    private int grpcServerPort;

    @Bean
    public ManagedChannel managedChannel() {
        return ManagedChannelBuilder.forAddress(grpcServerHost, grpcServerPort)
                .usePlaintext()
                .keepAliveTime(30, TimeUnit.SECONDS)
                .keepAliveTimeout(10, TimeUnit.SECONDS)
                .keepAliveWithoutCalls(true)
                .maxInboundMessageSize(10 * 1024 * 1024) // 10MB
                .intercept(new HeaderDebugInterceptor())
                .intercept(new ClientHeaderInterceptor())
                .build();
    }

    @Bean
    public SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub sequenceGeneratorServiceStub(
            ManagedChannel managedChannel) {
        return SequenceGeneratorServiceGrpc.newBlockingStub(managedChannel);
    }

    @Bean
    public AuthServiceGrpc.AuthServiceBlockingStub authServiceStub(ManagedChannel managedChannel) {
        return AuthServiceGrpc.newBlockingStub(managedChannel);
    }

}