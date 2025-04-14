package com.transaction.transaction_service.grpc.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;
import com.astro.shared.grpc.SequenceRequest;
import com.astro.shared.grpc.SequenceRegisterRequest;
import com.astro.shared.grpc.SequenceResponse;

public class SequenceGeneratorClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(SequenceGeneratorClient.class);

    public static String generateSequence(SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub stub,
            String sequenceName) {
        LOGGER.debug("Generating sequence for: {}", sequenceName);

        final SequenceRequest request = SequenceRequest.newBuilder().setSequenceName(sequenceName).build();
        final SequenceResponse response = stub.generateSequence(request);
        return response.getPvalue();
    }

    public static String registerSequence(SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub stub,
            String sequenceName, String prefix, int seqLength) {
        LOGGER.info("Registering sequence: {} with prefix: {} and length: {}", sequenceName, prefix, seqLength);

        final SequenceRegisterRequest request = SequenceRegisterRequest.newBuilder()
                .setSequenceName(sequenceName)
                .setPrefix(prefix)
                .setSeqLength(seqLength)
                .build();
        final SequenceResponse response = stub.registerSequence(request);
        return response.getPvalue();
    }
    
}
