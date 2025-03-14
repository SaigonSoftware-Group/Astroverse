package com.mongodb.apigateway.services;

import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.astro.shared.grpc.RegisterResponse;
import com.astro.shared.grpc.AuthServiceGrpc.AuthServiceBlockingStub;
import com.mongodb.apigateway.dtos.request.LoginReqDTO;
import com.mongodb.apigateway.dtos.request.RegisterReqDTO;
import com.mongodb.apigateway.dtos.response.LoginResDTO;
import com.mongodb.apigateway.dtos.response.RegisterResDTO;
import com.mongodb.apigateway.grpc.client.Client;
import com.netflix.discovery.shared.Pair;

@Service
public class AuthService {
    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());

    // @Autowired
    private AuthServiceBlockingStub stub;

    public LoginResDTO login(LoginReqDTO loginReqDTO) {
        LOGGER.info("Verifying login info for username: " + loginReqDTO.getUsername() + " and password: "
                + loginReqDTO.getPassword());
        Pair<String, String> tokenPair = Client.login(stub, loginReqDTO.getUsername(), loginReqDTO.getPassword());

        if (tokenPair == null) {
            return null;
        }

        return new LoginResDTO(tokenPair.first(), tokenPair.second());
    }

    public RegisterResDTO register(RegisterReqDTO registerReqDTO) {
        LOGGER.info("Creating new account with username: " + registerReqDTO.getUsername());
        RegisterResponse response = Client.register(stub, registerReqDTO);
        if (response.getSuccess()){
            return new RegisterResDTO(response);
        }
        return null;
    }
}
