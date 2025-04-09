package com.transaction.transaction_service.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.transaction.transaction_service.dtos.requests.TransactionRequestDTO;
import com.transaction.transaction_service.dtos.responses.ZaloPayResponseDTO;
import com.transaction.transaction_service.service.ZaloPayService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;


@Controller
@RequestMapping("/api/v1/payment/zalopay")
@Tag(name = "ZaloPay" , description = "ZaloPay API Payment")
public class ZaloPayController {

    @Autowired
    private ZaloPayService zaloPayService;

    @PostMapping("/createOrder")
    @ResponseStatus(HttpStatus.CREATED)
    public ZaloPayResponseDTO createPaymentTransaction(@RequestBody TransactionRequestDTO requestDTO) {
        try {
            String zaloPayRes = zaloPayService.createOrder(requestDTO.getAmount(), requestDTO.getDescription());

            if (zaloPayRes == null || zaloPayRes.isEmpty()) {
                return new ZaloPayResponseDTO("ERROR", "Failed to create ZALOPAY order. Please try again.");
            }

            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(zaloPayRes);
            String orderUrl = jsonNode.get("order_url").asText();

            return new ZaloPayResponseDTO("SUCCESS", orderUrl);

        } catch (Exception e) {
            return new ZaloPayResponseDTO("ERROR", "An error occurred while processing the payment.");
        }
    }


//    @PostMapping("/createOrder")
//    @Operation(summary = "Create order for ZaloPay payment",
//            parameters = {
//                    @Parameter(name = "amount", description = "Amount to be paid", required = true),
//                    @Parameter(name = "app_user", description = "User making the payment", required = true),
//                    @Parameter(name = "description", description = "Description of the order", required = true),
//                    @Parameter(name = "embed_data", description = "Additional data for the payment", required = false),
//                    @Parameter(name = "item", description = "List of items in the order", required = true)
//            })
//    public String makePayment(@RequestBody Map<String, Object> paymentDetails) {
//        return zaloPayService.createOrder(paymentDetails);
//    }
}
