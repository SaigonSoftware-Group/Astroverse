package com.account.account_service.grpc.client;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.astro.shared.grpc.AccountContentInfoServiceGrpc;
import com.astro.shared.grpc.ChapterExistRequest;
import com.astro.shared.grpc.ChapterExistResponse;
import com.astro.shared.grpc.NovelExistRequest;
import com.astro.shared.grpc.NovelExistResponse;
import com.astro.shared.grpc.Rating;
import com.astro.shared.grpc.RatingsRequest;
import com.astro.shared.grpc.RatingsResponse;

public class ContentClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentClient.class);

    public static boolean isChapterExist(AccountContentInfoServiceGrpc.AccountContentInfoServiceBlockingStub stub,
            String novelId, String chapterId) {
        LOGGER.info("Checking if novel exists with ID: {}", novelId);

        final ChapterExistRequest request = ChapterExistRequest.newBuilder()
                .setNovelId(novelId)
                .setChapterId(chapterId)
                .build();
        final ChapterExistResponse response = stub.isChapterExist(request);
        return response.getStatus();
    }

    public static boolean isNovelExist(AccountContentInfoServiceGrpc.AccountContentInfoServiceBlockingStub stub,
            String chapterId) {
        LOGGER.info("Checking if chapter exists with ID: {}", chapterId);

        final NovelExistRequest request = NovelExistRequest.newBuilder()
                .setNovelId(chapterId)
                .build();
        final NovelExistResponse response = stub.isNovelExist(request);
        return response.getStatus();
    }
    public static List<Rating> getRatingsByRatingIds(AccountContentInfoServiceGrpc.AccountContentInfoServiceBlockingStub stub,
            List<String> requests) {
        LOGGER.info("Getting rating for novel with ID: {}", requests);

        final RatingsRequest request = RatingsRequest.newBuilder()
                .addAllRatingIds(requests)
                .build();
        LOGGER.info("Request: {}", request);
        final RatingsResponse responses = stub.getRatingsByRatingIds(request);
        LOGGER.info("Response: {}", responses);
        return responses.getRatingList();
    }

}
