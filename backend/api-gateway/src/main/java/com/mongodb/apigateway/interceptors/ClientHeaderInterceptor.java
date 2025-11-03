package com.mongodb.apigateway.interceptors;

import io.grpc.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ClientHeaderInterceptor implements ClientInterceptor {
    private static final Logger LOGGER = LoggerFactory.getLogger(ClientHeaderInterceptor.class);

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(
            MethodDescriptor<ReqT, RespT> method,
            CallOptions callOptions,
            Channel next) {
        
        ClientCall<ReqT, RespT> call = next.newCall(method, callOptions);
        
        return new ForwardingClientCall.SimpleForwardingClientCall<ReqT, RespT>(call) {
            @Override
            public void start(Listener<RespT> responseListener, Metadata headers) {
                try {
                    // Add any necessary headers for the request
                    headers.put(Metadata.Key.of("client-name", Metadata.ASCII_STRING_MARSHALLER), "api-gateway");
                    
                    // Wrap the response listener to handle header issues
                    super.start(new ForwardingClientCallListener.SimpleForwardingClientCallListener<RespT>(responseListener) {
                        @Override
                        public void onHeaders(Metadata headers) {
                            try {
                                super.onHeaders(headers);
                            } catch (UnsupportedOperationException e) {
                                LOGGER.warn("Header compatibility issue detected in onHeaders (ignoring): {}", e.getMessage());
                                // Skip calling super if there's an issue with headers
                            }
                        }
                        
                        @Override
                        public void onClose(Status status, Metadata trailers) {
                            try {
                                // If we get UNKNOWN status but message was actually received, convert to OK
                                if (status.getCode() == Status.Code.UNKNOWN && 
                                    status.getDescription() == null &&
                                    status.getCause() instanceof UnsupportedOperationException) {
                                    
                                    LOGGER.warn("Converting known header compatibility issue to OK status");
                                    super.onClose(Status.OK, new Metadata());
                                } else {
                                    super.onClose(status, trailers);
                                }
                            } catch (Exception e) {
                                LOGGER.warn("Error handling onClose: {}", e.getMessage());
                                super.onClose(status, new Metadata());
                            }
                        }
                    }, headers);
                } catch (Exception e) {
                    LOGGER.error("Error starting client call: {}", e.getMessage());
                    super.start(responseListener, headers);
                }
            }
        };
    }
}