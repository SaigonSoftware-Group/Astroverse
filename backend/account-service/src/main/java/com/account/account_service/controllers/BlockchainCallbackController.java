package com.account.account_service.controllers;

import com.account.account_service.dtos.request.AllowPaymentReqDTO;
import com.account.account_service.services.BlockchainCallbackService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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
        callbackService.updateAccountState(username, walletAddress, shares, password, true, true);
    }

}
