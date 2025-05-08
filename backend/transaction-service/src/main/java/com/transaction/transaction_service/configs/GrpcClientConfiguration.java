package com.transaction.transaction_service.configs;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import com.astro.shared.grpc.AuthServiceGrpc;
import com.astro.shared.grpc.ContentInfoServiceGrpc;
import com.astro.shared.grpc.InfoServiceGrpc;
import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;
import com.astro.shared.grpc.TransactionServiceGrpc;

@Configuration
public class GrpcClientConfiguration {

    @Value("${grpc.server.host:config-server}")
    private String grpcConfigServerHost;

    @Value("${grpc.server.port:6565}")
    private int grpcConfigServerPort;

    @Value("${grpc.service.account.host:account-service}")
    private String grpcAccountServiceHost;

    @Value("${grpc.service.account.port:6565}")
    private int grpcAccountServicePort;

    @Value("${grpc.service.content.host:content-service}")
    private String grpcContentServiceHost;

    @Value("${grpc.service.content.port:6565}")
    private int grpcContentServicePort;

    @Bean(name = "configServerChannel")
    public ManagedChannel configServerChannel() {
        return ManagedChannelBuilder.forAddress(grpcConfigServerHost, grpcConfigServerPort)
                .usePlaintext()
                .build();
    }

    @Bean(name = "accountServiceChannel")
    public ManagedChannel accountServiceChannel() {
        return ManagedChannelBuilder.forAddress(grpcAccountServiceHost, grpcAccountServicePort)
                .usePlaintext()
                .build();
    }

    @Bean(name = "contentServiceChannel")
    public ManagedChannel contentServiceChannel() {
        return ManagedChannelBuilder.forAddress(grpcContentServiceHost, grpcContentServicePort)
                .usePlaintext()
                .build();
    }

    @Bean
    public SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub sequenceGeneratorServiceStub(
            @Qualifier("configServerChannel") ManagedChannel channel) {
        return SequenceGeneratorServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    public TransactionServiceGrpc.TransactionServiceBlockingStub transactionServiceBlockingStub(
            @Qualifier("accountServiceChannel") ManagedChannel channel) {
        return TransactionServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    public InfoServiceGrpc.InfoServiceBlockingStub infoServiceStub(
            @Qualifier("accountServiceChannel") ManagedChannel channel) {
        return InfoServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    public ContentInfoServiceGrpc.ContentInfoServiceBlockingStub contentInfoServiceStub(
            @Qualifier("contentServiceChannel") ManagedChannel channel) {
        return ContentInfoServiceGrpc.newBlockingStub(channel);
    }
}