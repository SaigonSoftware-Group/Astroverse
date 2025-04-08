package com.mongodb.apigateway.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingWebFilter implements WebFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestLoggingWebFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        long startTime = System.currentTimeMillis();

        String path = request.getPath().value();
        String method = request.getMethod().toString();
        String requestId = exchange.getRequest().getId();

        LOGGER.info("Incoming request [{}]: {} {}", requestId, method, path);

        // Log headers in debug mode
        if (LOGGER.isDebugEnabled()) {
            request.getHeaders().forEach((name, values) -> {
                values.forEach(value -> LOGGER.debug("Header {}: {}", name, value));
            });
        }

        // Add a hook to log the response status
        exchange.getResponse().beforeCommit(() -> {
            return Mono.fromRunnable(() -> {
                ServerHttpResponse response = exchange.getResponse();
                long executionTime = System.currentTimeMillis() - startTime;

                LOGGER.info("Request completed [{}]: {} {} - Status: {}, Time: {}ms",
                        requestId, method, path, response.getStatusCode(), executionTime);
            });
        });

        // Add authentication info if available
        return ReactiveSecurityContextHolder.getContext()
                .map(context -> {
                    Authentication authentication = context.getAuthentication();
                    if (authentication != null && authentication.isAuthenticated()) {
                        LOGGER.info("Request authenticated [{}]: User: {}, Authorities: {}",
                                requestId, authentication.getName(), authentication.getAuthorities());
                    } else {
                        LOGGER.info("Request not authenticated [{}]", requestId);
                    }
                    return context;
                })
                .then(chain.filter(exchange))
                .onErrorResume(e -> {
                    // For other errors, log normally and propagate
                    LOGGER.error("Error during request [{}]: {}", requestId, e.getMessage());
                    return Mono.error(e);
                });
    }
}