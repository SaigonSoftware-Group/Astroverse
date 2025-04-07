package com.content.content_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.content.content_service.event.ContentToAccountEvent;
import com.astro.shared.grpc.ContentToAccountServiceGrpc;
import com.astro.shared.grpc.RatingRequest;
import com.astro.shared.grpc.RatingResponse;

@Service
public class ContentToAccountServiceClient {
      private static final Logger LOGGER = LoggerFactory.getLogger(ContentToAccountServiceClient.class);
    
      @Autowired
      private ContentToAccountEvent contentToAccountEvent;
      
      public boolean addRatingToAccount(String accountId, String ratingId) {
            LOGGER.info("Adding rating to account");
            // Create the request
            return contentToAccountEvent.addRatingToAccount( accountId, ratingId);
      }
        public boolean deleteRatingFromAccount(String accountId, String ratingId) {
                LOGGER.info("Deleting rating from account");
                // Create the request
            return contentToAccountEvent.deleteRatingFromAccount(accountId, ratingId);
        }
      


}
