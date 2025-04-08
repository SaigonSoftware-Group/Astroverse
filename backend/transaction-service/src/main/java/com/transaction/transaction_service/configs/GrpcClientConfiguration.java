package com.transaction.transaction_service.configs;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import com.astro.shared.grpc.AuthServiceGrpc;
import com.astro.shared.grpc.InfoServiceGrpc;
import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;

@Configuration
public class GrpcClientConfiguration {

    @Value("${grpc.server.host:config-server}")
    private String grpcConfigServerHost;

    @Value("${grpc.server.port:6565}")
    private int grpcConfigServerPort;

    @Value("${grpc.api.gateway.host:gw}")
    private String grpcApiGatewayHost;

    @Value("${grpc.api.gateway.port:6565}")
    private int grpcApiGatewayPort;

    @Value("${grpc.service.account.host:asv}")
    private String grpcAccountServiceHost;

    @Value("${grpc.service.account.port:6565}")
    private int grpcAccountServicePort;

    @Bean(name = "configServerChannel")
    public ManagedChannel configServerChannel() {
        return ManagedChannelBuilder.forAddress(grpcConfigServerHost, grpcConfigServerPort)
                .usePlaintext()
                .build();
    }

    @Bean(name = "apiGatewayChannel")
    public ManagedChannel apiGatewayChannel() {
        return ManagedChannelBuilder.forAddress(grpcApiGatewayHost, grpcApiGatewayPort)
                .usePlaintext()
                .build();
    }

    @Bean(name = "accountServiceChannel")
    public ManagedChannel accountServiceChannel() {
        return ManagedChannelBuilder.forAddress(grpcAccountServiceHost, grpcAccountServicePort)
                .usePlaintext()
                .build();
    }

    @Bean
    public SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub sequenceGeneratorServiceStub(
            @Qualifier("configServerChannel") ManagedChannel channel) {
        return SequenceGeneratorServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    public AuthServiceGrpc.AuthServiceBlockingStub authServiceStub(
            @Qualifier("apiGatewayChannel") ManagedChannel channel) {
        return AuthServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    public InfoServiceGrpc.InfoServiceBlockingStub infoServiceStub(
            @Qualifier("accountServiceChannel") ManagedChannel channel) {
        return InfoServiceGrpc.newBlockingStub(channel);
    }
}