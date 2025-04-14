package com.content.content_service.grpc.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.astro.shared.grpc.ChapterRequest;
import com.astro.shared.grpc.ChapterResponse;
import com.astro.shared.grpc.ContentInfoServiceGrpc.ContentInfoServiceImplBase;
import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.services.ChapterService;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class TransactionServiceServer extends ContentInfoServiceImplBase {
    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionServiceServer.class);

    @Autowired
    private ChapterService chapterService;

    @Override
    public void isChapterExist(ChapterRequest request,
            StreamObserver<ChapterResponse> responseObserver) {
        LOGGER.info("Received isChapterExist request: {}", request);
        try {
            chapterService.getChapterById(request.getChapterId());
            ChapterResponse response = ChapterResponse.newBuilder()
                    .setStatus(true)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            if (e.getCause() instanceof ResourceNotFoundException) {
                ChapterResponse response = ChapterResponse.newBuilder()
                        .setStatus(false)
                        .build();
                responseObserver.onNext(response);
                responseObserver.onCompleted();
                return;
            }
            LOGGER.error("Error processing isChapterExist", e);
            responseObserver.onError(
                    io.grpc.Status.INTERNAL.withDescription("Failed to process isChapterExist").asRuntimeException());
        }

    }

}
