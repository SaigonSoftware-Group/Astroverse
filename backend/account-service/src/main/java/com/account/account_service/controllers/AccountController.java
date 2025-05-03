package com.account.account_service.controllers;

import java.io.IOException;
import java.util.Map;

import com.account.account_service.dtos.request.PincodeEnableReqDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.multipart.MultipartFile;

import com.account.account_service.dtos.request.AccountFullCreateReqDTO;
import com.account.account_service.dtos.request.AccountFullUpdateReqDTO;
import com.account.account_service.dtos.response.AccountCreateResDTO;
import com.account.account_service.dtos.response.AccountFullCreateResDTO;
import com.account.account_service.dtos.response.AccountFullUpdateResDTO;
import com.account.account_service.responses.ApiResponse;
import com.account.account_service.services.AccountService;
import com.account.account_service.services.S3Service;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/v1/account")
@Tag(name = "Account Management", description = "API for managing Account")
public class AccountController {
        private static final Logger LOGGER = LoggerFactory.getLogger(AccountController.class);

        @Autowired
        private AccountService accountService;

        @Autowired
        private S3Service s3Service; // AWS S3 service for presigned URLs

        @PostMapping("/add")
        @ResponseStatus(HttpStatus.CREATED)
        public ResponseEntity<ApiResponse<Object>> add(
                        @Parameter(description = "Account details to create", required = true, schema = @Schema(implementation = AccountFullCreateReqDTO.class)) @Valid @RequestBody AccountFullCreateReqDTO accountDTO,
                        ServletWebRequest request) {
                LOGGER.info("POST /add");

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(ApiResponse.created(accountService.save(accountDTO, AccountCreateResDTO.class),
                                                request.getRequest().getRequestURI()));
        }

        @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<ApiResponse<String>> getProfileImageUploadUrl(
                        // This can be updated with can upload alot of types
                        // currently only support for image with jpeg, png, jpg
                        @RequestPart(name = "file", required = true) MultipartFile file,
                        ServletWebRequest request) throws IOException {

                LOGGER.info("GET /upload");

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(s3Service.uploadFile(file),
                                                request.getRequest().getRequestURI()));
        }

        @PatchMapping("/update")
        public ResponseEntity<ApiResponse<Object>> update(
                        @Parameter(description = "Account details to update", required = true, schema = @Schema(implementation = AccountFullUpdateReqDTO.class)) @Valid @RequestBody AccountFullUpdateReqDTO accountDTO,
                        ServletWebRequest request) {

                LOGGER.info("PATCH /update with accountId: {}", accountDTO.getAccountId());

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(
                                                accountService.update(accountDTO, AccountFullUpdateResDTO.class),
                                                request.getRequest().getRequestURI()));
        }

        @DeleteMapping("/delete")
        public ResponseEntity<ApiResponse<Boolean>> delete(
                        @Parameter(description = "Account ID to delete", required = true) @RequestParam(name = "accoundId", required = true) String accountId,
                        ServletWebRequest request) {
                LOGGER.info("DELETE /delete/{}", accountId);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(accountService.deleteByAccountId(accountId),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/list")
        public ResponseEntity<ApiResponse<Page<AccountFullCreateResDTO>>> list(
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20, page = 0) Pageable pageable,
                        ServletWebRequest request) {
                LOGGER.info("GET /list with pageable: {}", pageable);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(
                                                accountService.findAll(pageable, AccountFullCreateResDTO.class),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/search")
        public ResponseEntity<ApiResponse<Page<AccountFullCreateResDTO>>> search(
                        @Parameter(description = "Search keyword username", name = "keyword") @RequestParam(required = true, name = "keyword") @NotNull @NotBlank String keyword,
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20, page = 0) Pageable pageable,
                        ServletWebRequest request) {

                LOGGER.info("GET /search with keyword: {}, pageable: {}", keyword, pageable);

                Page<AccountFullCreateResDTO> results = accountService.findByUsernameContaining(keyword, pageable,
                                AccountFullCreateResDTO.class);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(results, request.getRequest().getRequestURI()));
        }

        @GetMapping("/searchById")
        public ResponseEntity<ApiResponse<AccountFullCreateResDTO>> searchById(
                        @Parameter(description = "Search by accountId", name = "accountId") @RequestParam(required = true, name = "accountId") @NotNull @NotBlank String accountId,
                        ServletWebRequest request) {

                LOGGER.info("GET /search with accountId: {}", accountId);

                // Call the service to find the account by accountId
                AccountFullCreateResDTO result = accountService.findOneByAccountId(accountId,
                                AccountFullCreateResDTO.class);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(result, request.getRequest().getRequestURI()));
        }

        @GetMapping("/addHistory/{accountId}")
        public ResponseEntity<ApiResponse<Map<String, Object>>> addHistory(
                        @Parameter(description = "Account ID like novel", required = true) @PathVariable(name = "accountId", required = true) String accountId,
                        @Parameter(description = "Which novelId", required = true) @RequestParam(name = "novelId", required = true) String novelId,
                        @Parameter(description = "Which chapterId", required = true) @RequestParam(name = "chapterId", required = true) String chapterId,
                        ServletWebRequest request) {
                LOGGER.info("GET /like/{}", accountId);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(accountService.addHistory(accountId, novelId, chapterId),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/like/{accountId}")
        public ResponseEntity<ApiResponse<Map<String, Object>>> like(
                        @Parameter(description = "Account ID unlike novel", required = true) @PathVariable(name = "accountId", required = true) String accountId,
                        @Parameter(description = "Which novelId", required = true) @RequestParam(name = "novelId", required = true) String novelId,
                        ServletWebRequest request) {
                LOGGER.info("GET /like/{}", accountId);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(accountService.like(accountId, novelId),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/unlike/{accountId}")
        public ResponseEntity<ApiResponse<Map<String, Object>>> unlike(
                        @Parameter(description = "Account ID unlike novel", required = true) @PathVariable(name = "accountId", required = true) String accountId,
                        @Parameter(description = "Which novelId", required = true) @RequestParam(name = "novelId", required = true) String novelId,
                        ServletWebRequest request) {
                LOGGER.info("GET /unlike/{}", accountId);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(accountService.unlike(accountId, novelId),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/history/{accountId}")
        public ResponseEntity<ApiResponse<Page<Map<String, Object>>>> watched(
                        @Parameter(description = "Account ID unlike novel", required = true) @PathVariable(name = "accountId", required = true) String accountId,
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20, page = 0) Pageable pageable,
                        ServletWebRequest request) {
                LOGGER.info("GET /history/{}", accountId);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(accountService.watchedList(accountId, pageable),
                                                request.getRequest().getRequestURI()));
        }

        @GetMapping("/liked/{accountId}")
        public ResponseEntity<ApiResponse<Page<Map<String, String>>>> liked(
                        @Parameter(description = "Account ID unlike novel", required = true) @PathVariable(name = "accountId", required = true) String accountId,
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20, page = 0) Pageable pageable,
                        ServletWebRequest request) {
                LOGGER.info("GET /liked/{}", accountId);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(accountService.likedList(accountId, pageable),
                                                request.getRequest().getRequestURI()));
        }
        @GetMapping("/rated/{accountId}")
        public ResponseEntity<ApiResponse<Map<String, Object>>> rated(
                        @Parameter(description = "Account ID unlike novel", required = true) @PathVariable(name = "accountId", required = true) String accountId,
                        ServletWebRequest request) {
                LOGGER.info("GET /rated/{}", accountId);

                return ResponseEntity
                                .status(HttpStatus.OK)
                                .body(ApiResponse.success(accountService.ratedList(accountId),
                                                request.getRequest().getRequestURI()));
        }
        @PostMapping("/enablePincode/{accountId}")
        public ResponseEntity<ApiResponse<Object>> enablePincode(
                @Parameter(description = "Account ID enable Pincode") @PathVariable(name = "accountId") String accountId,
                @Parameter(description = "Pincode enable DTO") @Valid @RequestBody PincodeEnableReqDTO reqDTO,
                ServletWebRequest request){
                LOGGER.info("POST /enablePincode/{}", accountId);
                return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(accountService.setPincode(accountId,reqDTO),request.getRequest().getRequestURI()));
        }

}