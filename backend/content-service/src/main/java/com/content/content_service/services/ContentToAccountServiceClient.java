package com.content.content_service.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.content.content_service.event.ContentToAccountEvent;
import com.astro.shared.grpc.AccountInfoResponse;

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
        public List<AccountInfoResponse> getAccountInfos(List<String> accountIds) {
            LOGGER.info("Getting account info");
            // Create the request
            return contentToAccountEvent.getAccountInfos(accountIds);
        }
      


}
