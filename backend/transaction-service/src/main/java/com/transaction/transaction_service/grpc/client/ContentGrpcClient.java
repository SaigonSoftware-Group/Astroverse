package com.transaction.transaction_service.grpc.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.astro.shared.grpc.ChapterRequest;
import com.astro.shared.grpc.ChapterResponse;
import com.astro.shared.grpc.ContentInfoServiceGrpc;

public class ContentGrpcClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentGrpcClient.class);

    public static boolean isChapterExist(
            ContentInfoServiceGrpc.ContentInfoServiceBlockingStub stub,
            String chapterId) {
        LOGGER.info("Calling isChapterExist for chapterId: {}", chapterId);
        final ChapterRequest request = ChapterRequest.newBuilder()
                .setChapterId(chapterId).build();
        final ChapterResponse response = stub.isChapterExist(request);
        return response.getStatus();
    }
}
