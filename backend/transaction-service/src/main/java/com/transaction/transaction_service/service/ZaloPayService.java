package com.transaction.transaction_service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.transaction.transaction_service.configs.ZaloPayConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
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
    
    Long app_time = System.currentTimeMillis();

    String appTransId = dateFormatted + "_" + app_time;

    private RestTemplate restTemplate;

    @Autowired
    public ZaloPayService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String createOrder(int amount, String description) {

        // Create Request body        
        Map<String,Object> requestBody = new HashMap<>();
        requestBody.put("app_id", appId);
        requestBody.put("app_user", "ZaloPayDemo");
        requestBody.put("app_trans_id", appTransId);
        requestBody.put("app_time", app_time);
        requestBody.put("amount", amount);
        requestBody.put("item", "[]");
        requestBody.put("description", description);
        requestBody.put("embed_data", "{}");
        requestBody.put("bank_code", "");
        requestBody.put("mac", generateMac(requestBody));

        System.out.println("Request Body: " + requestBody);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.POST, entity, String.class);
        
        System.out.println("Response: " + response);

        return response.getBody();
    }


    String key1 = ZaloPayConfig.key1; // Key from ZaloPay

    public String generateMac(Map<String, Object> requestBody) {
        try {

            String hmacInput = requestBody.get("app_id") + "|" +
                               requestBody.get("app_trans_id") + "|" +
                               requestBody.get("app_user") + "|" +
                               requestBody.get("amount") + "|" +
                               requestBody.get("app_time") + "|" +
                               requestBody.get("embed_data") + "|" +
                               requestBody.get("item");

            System.out.println("hmacInput: " + hmacInput);

            return hmacSHA256(hmacInput, key1);

        } catch (Exception e) {
            throw new RuntimeException("Error generating MAC", e);
        }

    }

    private String hmacSHA256(String data, String key) throws NoSuchAlgorithmException {
        try {
            // Tạo đối tượng SecretKeySpec từ khóa
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

            // Khởi tạo Mac (Message Authentication Code) với thuật toán HMAC-SHA256
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKey);

            // Tính toán HMAC
            byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

            // Chuyển đổi byte[] thành chuỗi Hex
            return bytesToHex(hmacBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error generating HMAC-SHA256", e);
        }
    }

    // Phương thức chuyển byte[] thành chuỗi Hex
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

}
