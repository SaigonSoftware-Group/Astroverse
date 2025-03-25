package com.transaction.transaction_service.controllers;

import com.transaction.transaction_service.dtos.requests.TransactionRequestDTO;
import com.transaction.transaction_service.dtos.responses.TransactionResponseDTO;
import com.transaction.transaction_service.dtos.responses.VnPayResponseDTO;
import com.transaction.transaction_service.dtos.responses.ZaloPayResponseDTO;
import com.transaction.transaction_service.models.transaction.Transaction;
import com.transaction.transaction_service.service.ZaloPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@Controller
@RequestMapping("/api/v1/payment/zalopay")
@Tag(name = "ZaloPay" , description = "ZaloPay API Payment")
public class ZaloPayController {

    @Autowired
    private ZaloPayService zaloPayService;

    private String transactionId;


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


    @PostMapping("/createOrder")
    public ZaloPayResponseDTO createPaymentTransaction(@RequestBody TransactionRequestDTO requestDTO){

        String zaloPayRes = zaloPayService.createOrder(requestDTO.getAmount(), requestDTO.getDescription());

        // check url from VNPAY service
        if (zaloPayRes == null || zaloPayRes.isEmpty()) {
            return new ZaloPayResponseDTO(requestDTO.getTransactionId() ,"ERROR", "Failed to create ZALOPAY order. Please try again.");
        }

        transactionId = requestDTO.getTransactionId();
        // will be redirected by FE
        return new ZaloPayResponseDTO(requestDTO.getTransactionId(),"SUCCESS", zaloPayRes);
    }
}
