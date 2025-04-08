package com.transaction.transaction_service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.transaction.transaction_service.configs.ZaloPayConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;

import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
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

    private RestTemplate restTemplate;

    @Autowired
    public ZaloPayService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Autowired
    private SequenceGeneratorService sequenceGeneratorService;

    public String createOrder(int amount, String description) {

        // Gen Transaction ID random, you will need to change gen auto id
        ZonedDateTime now = ZonedDateTime.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
        // String dateFormatted = now.format(DateTimeFormatter.ofPattern("yyMMdd"));
        Long app_time = System.currentTimeMillis();
        // String appTransId = dateFormatted + "_" + app_time;
        String appTransId = sequenceGeneratorService.generateSequence("transaction");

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
        // requestBody.put("redirecturl", "https://localhost:8090/api/v1/payment/zalopay/callback");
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
    String key2 = ZaloPayConfig.key2; // Key from ZaloPay

    // public ResponseEntity<?> processCallback(Map<String, Object> payload) {
    //     Map<String, Object> result = new HashMap<>();

    //     try {
    //         // Lấy dữ liệu từ payload
    //         String dataStr = (String) payload.get("data");
    //         String reqMac = (String) payload.get("mac");

    //         // Tạo MAC từ dataStr
    //         String mac = generateMac(dataStr, ZaloPayConfig.key2);
    //         System.out.println("Generated MAC: " + mac);

    //         // Kiểm tra tính hợp lệ của callback
    //         if (!mac.equals(reqMac)) {
    //             // Callback không hợp lệ
    //             result.put("return_code", -1);
    //             result.put("return_message", "mac not equal");
    //         } else {
    //             // Callback hợp lệ, xử lý trạng thái giao dịch
    //             ObjectMapper objectMapper = new ObjectMapper();
    //             JsonNode dataJson = objectMapper.readTree(dataStr);

    //             String appTransId = dataJson.get("app_trans_id").asText();
    //             System.out.println("Update order's status = success where app_trans_id = " + appTransId);

    //             // Trả về thành công
    //             result.put("return_code", 1);
    //             result.put("return_message", "success");
    //         }
    //     } catch (Exception ex) {
    //         // Lỗi trong quá trình xử lý callback
    //         result.put("return_code", 0); // ZaloPay sẽ callback lại (tối đa 3 lần)
    //         result.put("return_message", ex.getMessage());
    //     }

    //     // Trả về kết quả cho ZaloPay
    //     return ResponseEntity.ok(result);
    // } 

    // private String generateMac(String data, String key) {
    //     try {
    //         SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    //         Mac mac = Mac.getInstance("HmacSHA256");
    //         mac.init(secretKey);
    //         byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    //         return bytesToHex(hmacBytes);
    //     } catch (Exception e) {
    //         throw new RuntimeException("Error generating MAC", e);
    //     }
    // }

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
