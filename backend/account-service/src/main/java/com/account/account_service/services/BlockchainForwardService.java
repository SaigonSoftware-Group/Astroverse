package com.account.account_service.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.HashMap;

@Service
public class BlockchainForwardService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BlockchainForwardService.class);
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${blockchain.api.base-url}")
    private String baseUrl;

    // ---------------------- GET methods ----------------------
    public Map<String, Object> getUserBalance(String address) {
        String url = baseUrl + "/balance/" + address;
        return restTemplate.getForObject(url, Map.class);
    }

    public Map<String, Object> getTransactionHistory(String address) {
        String url = baseUrl + "/transactions/" + address;
        return restTemplate.getForObject(url, Map.class);
    }

    // ---------------------- POST methods ----------------------

    public Map<String, Object> deposit(String address, String amount, String transactionId) {
        String url = baseUrl + "/deposit";

        Map<String, String> body = new HashMap<>();
        body.put("address", address);
        body.put("amount", amount);
        body.put("transactionId", transactionId);

        return postRequest(url, body);
    }

    public Map<String, Object> withdraw(String address, String amount, String share, String transactionId) {
        String url = baseUrl + "/withdraw";

        Map<String, String> body = new HashMap<>();
        body.put("address", address);
        body.put("amount", amount);
        body.put("share", share);
        body.put("transactionId", transactionId);

        return postRequest(url, body);
    }

    public Map<String, Object> transfer(String fromAddress, String toAddress, String amount, String share, String transactionId) {
        String url = baseUrl + "/transfer";

        Map<String, String> body = new HashMap<>();
        body.put("fromAddress", fromAddress);
        body.put("toAddress", toAddress);
        body.put("amount", amount);
        body.put("share", share);
        body.put("transactionId", transactionId);

        return postRequest(url, body);
    }

    // ---------------------- USER methods ----------------------

    public void createUser(String username, String email, String password, boolean isOauth) {
        String url = baseUrl + "/user";
        LOGGER.info("Oauth: {}", isOauth);
        Map<String, String> body = new HashMap<>();
        body.put("username", username);
        body.put("email", email);
        body.put("password",password);
        body.put("isOauth", String.valueOf(isOauth));
        LOGGER.info("Body: {}", body); //comment
        LOGGER.info("Blockchain Service call: {}", url);
        postRequest(url, body);
    }

    public Map<String, Object> regainShare(String address, String share){
        String url = baseUrl + "/users/regain-share";
        LOGGER.info("Blockchain Service call: {} with share: {}", url, share);
        Map<String,String> body = new HashMap<>();
        body.put("address",address);
        body.put("share",share);

        return postRequest(url,body);

    }

//    public Map<String, Object> getUserByAddress(String address) {
//        String url = baseUrl + "/user/address/" + address;
//        return restTemplate.getForObject(url, Map.class);
//    }
//
//    public Map<String, Object>[] getUsers() {
//        String url = baseUrl + "/user";
//        ResponseEntity<Map[]> response = restTemplate.getForEntity(url, Map[].class);
//        return response.getBody();
//    }
//
//    public Map<String, Object> changeUsername(String address, String newUsername, String privateKey) {
//        String url = baseUrl + "/user/username/" + address;
//
//        Map<String, String> body = new HashMap<>();
//        body.put("newUsername", newUsername);
//        if (privateKey != null) {
//            body.put("privateKey", privateKey);
//        }
//
//        return putRequest(url, body);
//    }
//
//    public Map<String, Object> changeEmail(String address, String newEmail, String privateKey) {
//        String url = baseUrl + "/user/email/" + address;
//
//        Map<String, String> body = new HashMap<>();
//        body.put("newEmail", newEmail);
//        if (privateKey != null) {
//            body.put("privateKey", privateKey);
//        }
//
//        return putRequest(url, body);
//    }


    // ---------------------- Helper method ----------------------

    private Map<String, Object> postRequest(String url, Map<String, String> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        LOGGER.info("Response from Blockchain Service: {}", response.getBody());
        return response.getBody();
    }
}
