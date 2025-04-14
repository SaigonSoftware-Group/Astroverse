package com.blockchain.blockchain_service.controllers;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.blockchain.blockchain_service.services.BlockchainService;

@RestController
@RequestMapping("/api/v1/blockchain")
public class BlockchainController {

    @Autowired
    private BlockchainService blockchainService;

    @PostMapping("/purchases")
    public ResponseEntity<Map<String, String>> recordPurchase(@RequestBody PurchaseRequest request) {
        try {
            String txHash = blockchainService.recordPurchase(
                    request.getPurchaseId(),
                    request.getContentId(),
                    new BigInteger(request.getAmount()));

            Map<String, String> response = new HashMap<>();
            response.put("transactionHash", txHash);
            response.put("status", "success");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("error", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @GetMapping("/verify")
    public ResponseEntity<Map<String, Boolean>> verifyOwnership(
            @RequestParam String address,
            @RequestParam String contentId) {
        try {
            boolean isOwner = blockchainService.verifyOwnership(address, contentId);

            Map<String, Boolean> response = new HashMap<>();
            response.put("isOwner", isOwner);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Boolean> response = new HashMap<>();
            response.put("isOwner", false);
            return ResponseEntity.status(500).body(response);
        }
    }
}
