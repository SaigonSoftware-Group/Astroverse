package com.account.account_service.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.astro.shared.grpc.Rating;
import com.astro.shared.grpc.AccountContentInfoServiceGrpc.AccountContentInfoServiceBlockingStub;
import com.account.account_service.grpc.client.ContentClient;

@Service
public class ContentGrpcClientService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentGrpcClientService.class);

    @Autowired
    private AccountContentInfoServiceBlockingStub accountContentInfoServiceBlockingStub;

    public boolean isChapterExist(String novelId, String chapterId) {
        LOGGER.info("Checking if chapter exists with ID: {}", chapterId);
        return ContentClient.isChapterExist(accountContentInfoServiceBlockingStub, novelId, chapterId);
    }

    public boolean isNovelExist(String novelId) {
        LOGGER.info("Checking if novel exists with ID: {}", novelId);
        return ContentClient.isNovelExist(accountContentInfoServiceBlockingStub, novelId);
    }
    public List<Rating> getRatingsByRatingIds(List<String> ratingIds) {
        LOGGER.info("Getting ratings for rating IDs: {}", ratingIds);
        return ContentClient.getRatingsByRatingIds(accountContentInfoServiceBlockingStub, ratingIds);
    }
}
