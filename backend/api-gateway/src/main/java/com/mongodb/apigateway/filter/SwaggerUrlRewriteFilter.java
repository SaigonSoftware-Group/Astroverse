package com.mongodb.apigateway.filter;

import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class SwaggerUrlRewriteFilter extends AbstractGatewayFilterFactory<SwaggerUrlRewriteFilter.Config> {
    private static final Logger logger = LoggerFactory.getLogger(SwaggerUrlRewriteFilter.class);

    @Value("${server.port:8080}")
    private int serverPort;

    public SwaggerUrlRewriteFilter() {
        super(Config.class);
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            logger.info("SwaggerUrlRewriteFilter processing request: {}", request.getURI());

            return chain.filter(exchange.mutate().response(decorateResponse(exchange, chain)).build());
        };
    }

    private ServerHttpResponseDecorator decorateResponse(ServerWebExchange exchange, GatewayFilterChain chain) {
        return new ServerHttpResponseDecorator(exchange.getResponse()) {
            @Override
            public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
                ServerHttpResponse response = getDelegate();
                String contentType = response.getHeaders().getFirst("Content-Type");

                // Only process JSON responses
                if (contentType != null && contentType.contains("application/json")) {
                    DataBufferFactory bufferFactory = response.bufferFactory();

                    return Flux.from(body)
                            .collectList()
                            .flatMap(dataBuffers -> {
                                try {
                                    DataBuffer joinedBuffer = dataBuffers.size() == 1 ? dataBuffers.get(0)
                                            : joinDataBuffers(dataBuffers, bufferFactory);

                                    byte[] content = new byte[joinedBuffer.readableByteCount()];
                                    joinedBuffer.read(content);
                                    DataBufferUtils.release(joinedBuffer);

                                    String responseBody = new String(content, StandardCharsets.UTF_8);
                                    logger.debug("Original response body: {}", responseBody);

                                    // Get the host from the request or use localhost
                                    String host = exchange.getRequest().getHeaders().getFirst("Host");
                                    if (host == null) {
                                        host = "localhost:" + serverPort;
                                    }

                                    // Replace service URLs with gateway URL in OpenAPI specs
                                    String modifiedBody = responseBody.replaceAll(
                                            "\"url\"\\s*:\\s*\"https?://[^\"]+\"",
                                            "\"url\":\"http://" + host + "\"");

                                    logger.debug("Modified response body: {}", modifiedBody);

                                    byte[] newContent = modifiedBody.getBytes(StandardCharsets.UTF_8);
                                    DataBuffer buffer = bufferFactory.wrap(newContent);

                                    // Update Content-Length header
                                    response.getHeaders().setContentLength(newContent.length);

                                    return getDelegate().writeWith(Mono.just(buffer));
                                } catch (Exception e) {
                                    logger.error("Error rewriting Swagger URLs", e);
                                    // If something goes wrong, write the original response
                                    return getDelegate().writeWith(Flux.fromIterable(dataBuffers));
                                }
                            });
                }

                // If not JSON or processing fails, pass through unchanged
                return super.writeWith(body);
            }
        };
    }

    private DataBuffer joinDataBuffers(List<? extends DataBuffer> dataBuffers, DataBufferFactory factory) {
            int totalSize = dataBuffers.stream().mapToInt(DataBuffer::readableByteCount).sum();
            DataBuffer result = factory.allocateBuffer(totalSize);
            dataBuffers.forEach(buffer -> {
            result.write(buffer);
            DataBufferUtils.release(buffer);
        });
        return result;
    }

    public static class Config {
        // Configuration properties if needed
    }
}