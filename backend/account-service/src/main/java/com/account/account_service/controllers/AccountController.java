package com.account.account_service.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import com.account.account_service.dtos.request.AccountCreateReqDTO;
import com.account.account_service.dtos.request.AccountLoginReqDTO;
import com.account.account_service.dtos.response.AccountLoginResDTO;
import com.account.account_service.responses.ApiResponse;
import com.account.account_service.services.AccountService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/account")
@Tag(name = "Account Management", description = "API for managing Account")
public class AccountController {

    @Autowired
    private AccountService accountService;

    private final static Logger LOGGER = LoggerFactory.getLogger(AccountController.class);

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ApiResponse<Object>> save(
            @Parameter(description = "Account details to create", required = true, schema = @Schema(implementation = AccountCreateReqDTO.class)) @Valid @RequestBody AccountCreateReqDTO accountDTO,
            ServletWebRequest request) {
        LOGGER.info("POST /add {}", accountDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(accountService.save(accountDTO),
                        request.getRequest().getRequestURI()));
    }

    @PostMapping("/auth/login")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponse<Object>> login(
            @Parameter(description = "Account details to login", required = true, schema = @Schema(implementation = AccountLoginReqDTO.class)) @Valid @RequestBody AccountLoginReqDTO accountDTO,
            ServletWebRequest request) {
        LOGGER.info("POST /login {}", accountDTO);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success(accountService.login(accountDTO, AccountLoginResDTO.class),
                        request.getRequest().getRequestURI()));
    }

    // @PostMapping("/auth/logout")
    // @PostMapping("/auth/refreshAccessToken")
    // @PostMapping("/auth/forgotPassword")
    // @PostMapping("/auth/verifyOTP")
    


}
