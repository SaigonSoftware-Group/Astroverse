package com.account.account_service.controllers;

import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import com.account.account_service.dtos.request.AccountCreateReqDTO;
import com.account.account_service.dtos.request.AccountLoginReqDTO;
import com.account.account_service.dtos.request.AccountLogoutReqDTO;
import com.account.account_service.dtos.request.AccountResetReqDTO;
import com.account.account_service.dtos.request.RefreshATReqDTO;
import com.account.account_service.dtos.response.AccountLoginResDTO;
import com.account.account_service.responses.ApiResponse;
import com.account.account_service.services.AuthService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@SecurityRequirements
@Tag(name = "Authentication Operation", description = "API for Authentication Operation")
public class AuthController {

        @Value("${app.frontend-url}")
        private String frontendUrl;

        @Autowired
        private AuthService authService;

        private final static Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

        @PostMapping("/register")
        @ResponseStatus(HttpStatus.CREATED)
        public ResponseEntity<ApiResponse<Object>> save(
                        @Parameter(description = "Account details to create", required = true, schema = @Schema(implementation = AccountCreateReqDTO.class)) @Valid @RequestBody AccountCreateReqDTO accountDTO,
                        ServletWebRequest request) {
                LOGGER.info("POST /add {}", accountDTO);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(ApiResponse.created(authService.save(accountDTO),
                                                request.getRequest().getRequestURI()));
        }

        @PostMapping("/login")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Object>> login(
                        @Parameter(description = "Account details to login", required = true, schema = @Schema(implementation = AccountLoginReqDTO.class)) @Valid @RequestBody AccountLoginReqDTO accountDTO,
                        ServletWebRequest request) {
                LOGGER.info("POST /login {}", accountDTO);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(authService.login(accountDTO, AccountLoginResDTO.class),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/authorize")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Object>> loginOAuth(
                        @Parameter(description = "Authorization code to exchange RT and AT with OAuth", required = true) @RequestParam(name = "code", required = true) String authorizationCode,
                        ServletWebRequest request) {
                LOGGER.info("GET /login-oauth with authCode {}", authorizationCode);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(
                                                authService.loginOAuth(authorizationCode, AccountLoginResDTO.class),
                                                request.getRequest().getRequestURI()));
        }

        @PostMapping("/refreshAT")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Object>> refreshAccessToken(
                        @Parameter(description = "DTO for request to refresh access token", required = true, schema = @Schema(implementation = RefreshATReqDTO.class)) @Valid @RequestBody RefreshATReqDTO refreshATReqDTO,
                        ServletWebRequest request) {
                LOGGER.info("GET /refreshAT with RT {}", refreshATReqDTO.getRefreshToken());

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(
                                                authService.refreshAccessToken(refreshATReqDTO,
                                                                AccountLoginResDTO.class),
                                                request.getRequest().getRequestURI()));
        }

        @PostMapping("/logout")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Object>> logout(
                        @Parameter(description = "Account details to logout", required = true, schema = @Schema(implementation = AccountLogoutReqDTO.class)) @Valid @RequestBody AccountLogoutReqDTO accountDTO,
                        ServletWebRequest request) {
                LOGGER.info("POST /logout {}", accountDTO);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(authService.logout(accountDTO),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/verify")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Object>> verifyAccount(
                        @RequestParam(name = "token", required = true) String token,
                        ServletWebRequest request) {
                LOGGER.info("GET /verify?token={}", token);

                boolean result = authService.verifyAccount(token);

                // Redirect to appropriate page in frontend
                URI redirectUri = URI.create(frontendUrl + "/verify-email?state=" + (result ? "success" : "failed"));

                return ResponseEntity.status(HttpStatus.FOUND)
                                .location(redirectUri)
                                .build();

                // return ResponseEntity
                // .status(HttpStatus.OK)
                // .body(ApiResponse.success(authService.verifyAccount(token),
                // request.getRequest().getRequestURI()));
        }

        @PostMapping("/reset-password")
        public ResponseEntity<ApiResponse<Object>> resetPassword(
                        @RequestParam(name = "token", required = true) String token,
                        @Parameter(description = "Account details to reset password", required = true, schema = @Schema(implementation = AccountResetReqDTO.class)) @Valid @RequestBody AccountResetReqDTO accountDTO,
                        ServletWebRequest request) {
                LOGGER.info("POST /resetPwd {}", accountDTO);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(authService.resetPassword(token, accountDTO),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/send-reset-email")
        public ResponseEntity<ApiResponse<Object>> sendResetEmail(
                        @RequestParam(name = "email", required = true) String email,
                        @RequestParam(name = "accountId", required = true) String accountId,
                        ServletWebRequest request) {
                LOGGER.info("GET /send-reset-email?email={}", email);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(authService.sendResetPasswordEmail(accountId, email),
                                                request.getRequest().getRequestURI()));
        }

}
