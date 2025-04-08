package com.transaction.transaction_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;
import com.transaction.transaction_service.grpc.client.SequenceGeneratorClient;

@Service
public class SequenceGeneratorService {
    private static final Logger LOGGER = LoggerFactory.getLogger(SequenceGeneratorService.class);

    @Autowired
    private SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub sequenceGeneratorStub;

    public String generateSequence(String entityClass) {
        LOGGER.info("Generating sequence for entity: {}", entityClass.toLowerCase());
        String seqName = entityClass.toLowerCase();
        return SequenceGeneratorClient.generateSequence(sequenceGeneratorStub, seqName);
    }
}