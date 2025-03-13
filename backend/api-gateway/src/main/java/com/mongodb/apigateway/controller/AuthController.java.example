package com.mongodb.apigateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.ServletWebRequest;

import com.mongodb.apigateway.dtos.request.LoginReqDTO;
import com.mongodb.apigateway.dtos.request.RegisterReqDTO;
import com.mongodb.apigateway.dtos.response.LoginResDTO;
import com.mongodb.apigateway.dtos.response.RegisterResDTO;
import com.mongodb.apigateway.responses.ApiResponse;
import com.mongodb.apigateway.services.AuthService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponse<Object>> login(
            @Parameter(description = "Login details", required = true, schema = @Schema(implementation = LoginReqDTO.class)) @Valid @RequestBody LoginReqDTO loginReqDTO,
            ServletWebRequest request) {
        LOGGER.info("POST /login");

        LoginResDTO token = authService.login(loginReqDTO);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(token, request.getRequest().getRequestURI()));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponse<Object>> register(
            @Parameter(description = "Register details", required = true, schema = @Schema(implementation = RegisterReqDTO.class)) @Valid @RequestBody RegisterReqDTO registerReqDTO,
            ServletWebRequest request) {
        LOGGER.info("POST /register");

        RegisterResDTO registerDTO = authService.register(registerReqDTO);

        if (registerDTO == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Register failed", request.getRequest().getRequestURI()));
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(registerDTO, request.getRequest().getRequestURI()));
    }
}