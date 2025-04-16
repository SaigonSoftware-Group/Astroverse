package com.content.content_service.grpc.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.astro.shared.grpc.ChapterExistRequest;
import com.astro.shared.grpc.ChapterExistResponse;
import com.astro.shared.grpc.NovelExistRequest;
import com.astro.shared.grpc.NovelExistResponse;
import com.astro.shared.grpc.AccountContentInfoServiceGrpc.AccountContentInfoServiceImplBase;
import com.content.content_service.exceptions.ResourceNotFoundException;
import com.content.content_service.services.ChapterService;
import com.content.content_service.services.NovelService;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class AccountServer extends AccountContentInfoServiceImplBase {
    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionServiceServer.class);

    @Autowired
    private ChapterService chapterService;

    @Autowired
    private NovelService novelService;

    @Override
    public void isChapterExist(ChapterExistRequest request,
            StreamObserver<ChapterExistResponse> responseObserver) {
        LOGGER.info("Received isChapterExist request: {}", request);
        try {
            chapterService.getChapterById(request.getChapterId());
            ChapterExistResponse response = ChapterExistResponse.newBuilder()
                    .setStatus(true)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            if (e.getCause() instanceof ResourceNotFoundException) {
                ChapterExistResponse response = ChapterExistResponse.newBuilder()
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

    @Override
    public void isNovelExist(NovelExistRequest request,
            StreamObserver<NovelExistResponse> responseObserver) {
        LOGGER.info("Received isNovelExist request: {}", request);
        try {
            novelService.getNovelById(request.getNovelId());
            NovelExistResponse response = NovelExistResponse.newBuilder()
                    .setStatus(true)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            if (e.getCause() instanceof ResourceNotFoundException) {
                NovelExistResponse response = NovelExistResponse.newBuilder()
                        .setStatus(false)
                        .build();
                responseObserver.onNext(response);
                responseObserver.onCompleted();
                return;
            }
            LOGGER.error("Error processing isNovelExist", e);
            responseObserver.onError(
                    io.grpc.Status.INTERNAL.withDescription("Failed to process isNovelExist").asRuntimeException());
        }
    }
}
