package com.transaction.transaction_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.astro.shared.grpc.ContentInfoServiceGrpc;
import com.transaction.transaction_service.grpc.client.ContentGrpcClient;

@Service
public class ContentGrpcService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContentGrpcService.class);

    @Autowired
    private ContentInfoServiceGrpc.ContentInfoServiceBlockingStub contentInfoServiceStub;

    public boolean isProductExist(String productId) {
        LOGGER.info("Calling isChapterExist for chapterId: {}", productId);
        if(productId.contains("PREMIUM")) {
            return true;
        }
        return ContentGrpcClient.isChapterExist(contentInfoServiceStub, productId);
    }
}
