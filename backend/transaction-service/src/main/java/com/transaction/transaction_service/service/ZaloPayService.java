package com.transaction.transaction_service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.transaction.transaction_service.configs.ZaloPayConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;

import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Service
public class ZaloPayService {
    
    
    int appId = ZaloPayConfig.appId;
    String apiUrl = ZaloPayConfig.apiUrl;

    ZonedDateTime now = ZonedDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
    String dateFormatted = now.format(DateTimeFormatter.ofPattern("yyMMdd"));
    
    String orderId = "007242";

    String appTransId = dateFormatted + "_" + orderId;

    private RestTemplate restTemplate;

    @Autowired
    public ZaloPayService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String createOrder(Map<String, Object> paymentDetails){

        // Create Request body        
        Map<String,Object> requestBody = new HashMap<>();
        requestBody.put("app_id", appId);
        requestBody.put("app_user", paymentDetails.get("app_user"));
        requestBody.put("app_trans_id", appTransId);
        requestBody.put("app_time", System.currentTimeMillis());
        requestBody.put("amount", paymentDetails.get("amount"));
        requestBody.put("item", paymentDetails.get("item"));
        requestBody.put("description", paymentDetails.get("description"));
        requestBody.put("embed_data", paymentDetails.get("embed_data"));
        requestBody.put("bank_code", "zalopayapp");
        requestBody.put("mac", generateMac(requestBody));


        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, String.class);
        
        return response.getBody();
    }


    private String key1 = ZaloPayConfig.key1; // Key nhận từ ZaloPay

    public String generateMac(Map<String, Object> requestBody) {
        try {
        
            // Tạo chuỗi hmac_input theo đúng định dạng từ API ZaloPay
            String hmacInput = requestBody.get("app_id") + "|" +
                               requestBody.get("app_trans_id") + "|" +
                               requestBody.get("app_user") + "|" +
                               requestBody.get("amount") + "|" +
                               requestBody.get("app_time") + "|" +
                               requestBody.get("embed_data") + "|" +
                               requestBody.get("item");

            // Khởi tạo HMAC với thuật toán HmacSHA256
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(key1.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256_HMAC.init(secret_key);

            // Tính toán MAC (chữ ký)
            byte[] macBytes = sha256_HMAC.doFinal(hmacInput.getBytes(StandardCharsets.UTF_8));

            // Chuyển đổi macBytes sang định dạng Hex
            return bytesToHex(macBytes); // Trả về chữ ký dưới dạng Hex
        } catch (Exception e) {
            throw new RuntimeException("Error generating MAC", e);
        }
    }

    // Hàm chuyển đổi byte array sang String (Hex format)
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
