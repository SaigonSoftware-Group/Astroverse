package com.account.account_service.config;

import com.account.account_service.interceptors.HeaderSanitizationInterceptor;
import net.devh.boot.grpc.server.interceptor.GrpcGlobalServerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcServerConfiguration {

    @Bean
    @GrpcGlobalServerInterceptor
    public HeaderSanitizationInterceptor headerSanitizationInterceptor() {
        return new HeaderSanitizationInterceptor();
    }
}