package com.transaction.transaction_service.controllers;

import com.transaction.transaction_service.service.BlockchainCallbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/callback")
public class BlockchainCallbackController {
    private static final Logger LOGGER = LoggerFactory.getLogger(BlockchainCallbackController.class);

    @Autowired
    private BlockchainCallbackService blockchainCallbackService;

    @GetMapping("/verify")
    public void verify(@RequestParam(name = "transactionId") String transactionId) {
        blockchainCallbackService.verify(transactionId);
    }

}
