package com.mongodb.apigateway.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class GatewayLoggingFilter implements GlobalFilter {
    private static final Logger LOG = LoggerFactory.getLogger(GatewayLoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        LOG.info("Processing {} request to {}", request.getMethod(), request.getURI());
        request.getHeaders().forEach((name, values) -> {
            values.forEach(value -> LOG.debug("Header {}: {}", name, value));
        });

        return chain.filter(exchange)
            .doOnSuccess(aVoid -> LOG.info("Completed processing: {}", exchange.getResponse().getStatusCode()))
            .doOnError(throwable -> LOG.error("Error processing: {}", throwable.getMessage()));
    }
}
