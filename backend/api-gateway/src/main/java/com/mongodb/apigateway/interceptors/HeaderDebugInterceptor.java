package com.mongodb.apigateway.interceptors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.grpc.CallOptions;
import io.grpc.Channel;
import io.grpc.ClientCall;
import io.grpc.ClientInterceptor;
import io.grpc.ForwardingClientCall;
import io.grpc.ForwardingClientCallListener;
import io.grpc.Metadata;
import io.grpc.MethodDescriptor;
import io.grpc.Status;

public class HeaderDebugInterceptor implements ClientInterceptor {
    private static final Logger LOGGER = LoggerFactory.getLogger(HeaderDebugInterceptor.class);

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
            MethodDescriptor<ReqT, RespT> method, CallOptions callOptions, Channel next) {

        LOGGER.info("Making gRPC call to {}", method.getFullMethodName());

        ClientCall<ReqT, RespT> call = next.newCall(method, callOptions);
        return new ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(call) {
            @Override
            public void start(Listener<RespT> responseListener, Metadata headers) {
                LOGGER.info("Sending headers: {}", headers);
                super.start(
                        new ForwardingClientCallListener.SimpleForwardingClientCallListener<RespT>(responseListener) {
                            @Override
                            public void onHeaders(Metadata headers) {
                                LOGGER.info("Received headers: {}", headers);
                                super.onHeaders(headers);
                            }

                            @Override
                            public void onMessage(RespT message) {
                                LOGGER.info("Received message: {}", message);
                                super.onMessage(message);
                            }

                            @Override
                            public void onClose(Status status, Metadata trailers) {
                                try {
                                    LOGGER.info("Call closed with status code: {}", status.getCode());
                                    if (status.getDescription() != null) {
                                        LOGGER.info("Status description: {}", status.getDescription());
                                    }

                                    // Add special handling for UnsupportedOperationException
                                    if (status.getCause() instanceof UnsupportedOperationException) {
                                        LOGGER.warn(
                                                "Encountered known Netty compatibility issue, continuing with operation");
                                    } else if (status.getCause() != null) {
                                        LOGGER.info("Status cause: {}", status.getCause().getClass().getName());
                                    }

                                    // Safer way to log trailers
                                    if (trailers != null) {
                                        try {
                                            LOGGER.info("Call closed with {} trailer keys", trailers.keys().size());
                                        } catch (UnsupportedOperationException e) {
                                            LOGGER.warn(
                                                    "Cannot access trailer keys due to UnsupportedOperationException");
                                        }
                                    } else {
                                        LOGGER.info("No trailers received");
                                    }
                                } catch (Exception e) {
                                    LOGGER.warn("Error logging gRPC close status: {}", e.getMessage());
                                } finally {
                                    super.onClose(status, trailers);
                                }
                            }
                        }, headers);
            }
        };
    }
}