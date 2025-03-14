package com.transaction.transaction_service.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.transaction.transaction_service.service.VNPayService;
import com.transaction.transaction_service.service.ZaloPayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.servlet.http.HttpServletRequest;


@Controller
@RequestMapping("/api/v1/payment")
public class PaymentController {    
    
    @Autowired
    private VNPayService vnPayService;
    private ZaloPayService zaloPayService;


    @GetMapping("")
    public String home(){
        return "index";
    }

    @PostMapping("/submitOrder")
    public String submidOrder(@RequestParam("amount") int orderTotal,
                              @RequestParam("orderInfo") String orderInfo,
                              HttpServletRequest request){
        String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
        String vnpayUrl = vnPayService.createOrder(orderTotal, orderInfo, baseUrl);
        return "redirect:" + vnpayUrl;
    }

    @GetMapping("/vnpay-payment")
    public String GetMapping(HttpServletRequest request, Model model){
        int paymentStatus =vnPayService.orderReturn(request);

        String orderInfo = request.getParameter("vnp_OrderInfo");
        String paymentTime = request.getParameter("vnp_PayDate");
        String transactionId = request.getParameter("vnp_TransactionNo");
        String totalPrice = request.getParameter("vnp_Amount");

        model.addAttribute("orderId", orderInfo);
        model.addAttribute("totalPrice", totalPrice);
        model.addAttribute("paymentTime", paymentTime);
        model.addAttribute("transactionId", transactionId);

        return paymentStatus == 1 ? "ordersuccess" : "orderfail";
    }


    @PostMapping("/zalopay/createOrder")
    @Operation(summary = "Create order for ZaloPay payment",
    parameters = {
        @Parameter(name = "amount", description = "Amount to be paid", required = true),
        @Parameter(name = "app_trans_id", description = "Unique transaction ID", required = true),
        @Parameter(name = "app_user", description = "User making the payment", required = true),
        @Parameter(name = "description", description = "Description of the order", required = true),
        @Parameter(name = "embed_data", description = "Additional data for the payment", required = false),
        @Parameter(name = "item", description = "List of items in the order", required = true)
    })
    public String makePayment(@RequestBody Map<String, Object> paymentDetails) {
        return zaloPayService.createOrder(paymentDetails);
    }


}

