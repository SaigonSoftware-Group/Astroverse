package com.mongodb.configserver.grpc.server;

import net.devh.boot.grpc.server.service.GrpcService;

import com.mongodb.configserver.services.SequenceGeneratorService;
import com.astro.shared.grpc.SequenceRequest;
import com.astro.shared.grpc.SequenceResponse;
import com.astro.shared.grpc.SequenceRegisterRequest;
import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;
import org.springframework.beans.factory.annotation.Autowired;
import io.grpc.stub.StreamObserver;

@GrpcService
public class Server extends SequenceGeneratorServiceGrpc.SequenceGeneratorServiceImplBase {

    @Autowired
    private SequenceGeneratorService sequenceGeneratorService;

    @Override
    public void generateSequence(final SequenceRequest request,
            final StreamObserver<SequenceResponse> responseObserver) {
        final String sequenceName = request.getSequenceName();
        final SequenceResponse response = SequenceResponse.newBuilder()
                .setPvalue(sequenceGeneratorService.generateSequence(sequenceName)).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void registerSequence(final SequenceRegisterRequest request,
            final StreamObserver<SequenceResponse> responseObserver) {
        final String sequenceName = request.getSequenceName();
        final String prefix = request.getPrefix();
        final int seqLength = request.getSeqLength();
        final SequenceResponse response = SequenceResponse.newBuilder()
                .setPvalue(sequenceGeneratorService.registerSequence(sequenceName, prefix, seqLength)).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}