package com.account.account_service.controllers;

import com.account.account_service.dtos.request.AllowPaymentReqDTO;
import com.account.account_service.services.BlockchainCallbackService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/callback")
@Tag(name = "Callback Operation", description = "API for Callback Operation")
public class BlockchainCallbackController {
    private static final Logger LOGGER = LoggerFactory.getLogger(BlockchainCallbackController.class);

    @Autowired
    private BlockchainCallbackService callbackService;

    @PostMapping("/allowPayment")
    public void allowAccountPayment(@RequestBody AllowPaymentReqDTO reqDTO) throws Exception {
        String username = reqDTO.getUsername();
        String walletAddress = reqDTO.getAddress();
        List<String> shares = reqDTO.getShares();
        String password = reqDTO.getPassword();
        boolean oauth = "true".equalsIgnoreCase(reqDTO.getOauth())? true : false;
        LOGGER.info("Allowing payment for user: {} with shares: {}, {}, {} and oauth: {} {}", username, shares.get(0), shares.get(1), shares.get(2), oauth, reqDTO.getOauth());
        //only send welcome mail if oauth is true but have to pass 2 values because dont want to break the previous code
        callbackService.updateAccountState(username, walletAddress, shares, password, true, oauth, oauth);
    }

}
