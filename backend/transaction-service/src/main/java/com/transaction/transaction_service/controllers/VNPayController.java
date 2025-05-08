package com.transaction.transaction_service.controllers;

import com.transaction.transaction_service.dtos.requests.TransactionRequestDTO;
import com.transaction.transaction_service.dtos.responses.VnPayResponseDTO;
import com.transaction.transaction_service.enums.VerifyType;
import com.transaction.transaction_service.events.TransactionStatusEvent;
import com.transaction.transaction_service.service.VNPayService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/v1/payment/vnpay")
@Tag(name = "VNPay", description = "VNPay API")
public class VNPayController {

    private final ApplicationEventPublisher eventPublisher;
    @Autowired
    private VNPayService vnPayService;
    private String transactionId;

    @Value("${app.base-url}")
    private String baseUrl;

    @Autowired
    public VNPayController(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @GetMapping("")
    public String home() {
        return "index";
    }

    @PostMapping("/createOrder")
    @ResponseStatus(HttpStatus.CREATED)
    public VnPayResponseDTO createPaymentTransaction(String transId, @RequestBody TransactionRequestDTO requestDTO,
            HttpServletRequest webRequest) {
        // String baseUrl = webRequest.getScheme() + "://" + webRequest.getServerName()
        // + ":" + webRequest.getServerPort();
        // String baseUrl = webRequest.getScheme() + "://" + "localhost" + ":" + "8080";
        String baseUrl = this.baseUrl;

        String vnpayUrl = vnPayService.createOrder(webRequest, requestDTO.getAmount(), requestDTO.getDescription(),
                baseUrl, transId);

        // check url from VNPAY service
        if (vnpayUrl == null || vnpayUrl.isEmpty()) {
            return new VnPayResponseDTO("ERROR", "Failed to create VNPAY order. Please try again.");
        }
        // will be redirected by FE
        return new VnPayResponseDTO("SUCCESS", vnpayUrl);
    }

    @GetMapping("/payment-status/{transId}")
    @ResponseStatus(HttpStatus.OK)
    public String GetMapping(
            @PathVariable(name = "transId", required = true) String transId,
            HttpServletRequest request, Model model) {
        int paymentStatus = vnPayService.orderReturn(request);

        String orderInfo = request.getParameter("vnp_OrderInfo");
        String paymentTime = request.getParameter("vnp_PayDate");
        String transactionId = request.getParameter("vnp_TransactionNo");
        String totalPrice = request.getParameter("vnp_Amount");

        model.addAttribute("orderInfo", orderInfo);
        model.addAttribute("paymentTime", paymentTime);
        model.addAttribute("transactionId", transactionId);
        model.addAttribute("totalPrice", totalPrice);

        // Publish event
        String status = (paymentStatus == 1) ? "SUCCESS" : "FAILED";
        eventPublisher.publishEvent(new TransactionStatusEvent(this, transId, status));

        return (paymentStatus == 1) ? "ordersuccess" : "orderfail";
    }

    // @PostMapping("/submitOrder")
    // @Operation(summary = "Create order for VNPay payment",
    // parameters = {
    // @Parameter(name = "amount", description = "Amount to be paid", required =
    // true),
    // @Parameter(name = "orderInfo", description = "Name of order", required =
    // true)
    // })
    // public String submidOrder(@RequestParam("amount") int orderTotal,
    // @RequestParam("orderInfo") String orderInfo,
    // HttpServletRequest request){
    // String baseUrl = request.getScheme() + "://" + request.getServerName() + ":"
    // + request.getServerPort();
    // String vnpayUrl = vnPayService.createOrder(request ,orderTotal, orderInfo,
    // baseUrl);
    // return "redirect:" + vnpayUrl;
    // }

    
}



