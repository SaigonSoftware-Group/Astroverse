package com.account.account_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.account.account_service.grpc.client.SequenceGeneratorClient;

import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;

@Service
public class SequenceGeneratorServiceClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(SequenceGeneratorServiceClient.class);

    @Autowired
    private SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub sequenceGeneratorStub;

    public String generateSequence(String entityClass) {
        LOGGER.info("Generating sequence for entity: {}", entityClass.toLowerCase());
        String seqName = entityClass.toLowerCase();
        return SequenceGeneratorClient.generateSequence(sequenceGeneratorStub, seqName);
    }
}