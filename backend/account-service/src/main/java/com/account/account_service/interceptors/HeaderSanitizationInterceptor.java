package com.account.account_service.interceptors;

import io.grpc.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class HeaderSanitizationInterceptor implements ServerInterceptor {
    private static final Logger LOGGER = LoggerFactory.getLogger(HeaderSanitizationInterceptor.class);

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        LOGGER.debug("Received gRPC call to {}", call.getMethodDescriptor().getFullMethodName());

        // Create a wrapper ServerCall that sanitizes headers before sending
        ServerCall<ReqT, RespT> wrappedCall = new ForwardingServerCall.SimpleForwardingServerCall<ReqT, RespT>(call) {
            @Override
            public void sendHeaders(Metadata headers) {
                try {
                    // Remove problematic headers or sanitize them
                    Metadata sanitized = new Metadata();
                    // Only copy essential headers
                    Metadata.Key<String> statusCodeKey = Metadata.Key.of("status-code", Metadata.ASCII_STRING_MARSHALLER);
                    if (headers.containsKey(statusCodeKey)) {
                        sanitized.put(statusCodeKey, headers.get(statusCodeKey));
                    }
                    if (headers.containsKey(Metadata.Key.of("status-code", Metadata.ASCII_STRING_MARSHALLER))) {
                        sanitized.put(Metadata.Key.of("status-code", Metadata.ASCII_STRING_MARSHALLER), headers.get(Metadata.Key.of("status-code", Metadata.ASCII_STRING_MARSHALLER)));
                    }

                    super.sendHeaders(sanitized);
                } catch (Exception e) {
                    LOGGER.warn("Error sanitizing headers: {}", e.getMessage());
                    super.sendHeaders(new Metadata()); // Send empty headers if there's an issue
                }
            }

            @Override
            public void close(Status status, Metadata trailers) {
                try {
                    // Make sure status is populated
                    if (status == null) {
                        status = Status.UNKNOWN;
                    }

                    // Sanitize trailers
                    Metadata sanitizedTrailers = new Metadata();

                    super.close(status, sanitizedTrailers);
                } catch (Exception e) {
                    LOGGER.warn("Error in close with trailers: {}", e.getMessage());
                    super.close(Status.INTERNAL.withDescription("Error processing response"), new Metadata());
                }
            }
        };

        return next.startCall(wrappedCall, headers);
    }
}