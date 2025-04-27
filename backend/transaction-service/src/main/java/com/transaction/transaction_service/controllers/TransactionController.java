package com.transaction.transaction_service.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.transaction.transaction_service.responses.ApiResponse;
import com.transaction.transaction_service.dtos.requests.TransactionRequestDTO;
import com.transaction.transaction_service.dtos.requests.TransferRequestDTO;
import com.transaction.transaction_service.dtos.requests.WithdrawRequestDTO;
import com.transaction.transaction_service.dtos.responses.TransactionResponseDTO;
import com.transaction.transaction_service.models.transaction.Transaction;
import com.transaction.transaction_service.responses.ApiResponse;
import com.transaction.transaction_service.service.TransactionService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transaction")
@RequiredArgsConstructor
@Tag(name = "Transaction", description = "The Transaction API")
public class TransactionController {
        private final static Logger LOGGER = LoggerFactory.getLogger(TransactionController.class);

        // when Spring Boot creates an instance of TransactionController, it will inject
        // an instance of TransactionService
        @Autowired // used to automatically inject dependencies into a Spring bean
        private final TransactionService transactionService;

        @PostMapping("/deposit")
        @ResponseStatus(HttpStatus.CREATED)
        public ResponseEntity<ApiResponse<TransactionResponseDTO>> createTransaction(
                        @Parameter(description = "Transaction details to create", required = true, schema = @Schema(implementation = TransactionRequestDTO.class)) @Valid @RequestBody TransactionRequestDTO requestDTO,
                        ServletWebRequest webRequest) {

                LOGGER.info("POST:Creating transaction: {}", requestDTO);

                // Check PaymentMethod will be chosen by user
                if ("vnpay".equalsIgnoreCase(requestDTO.getPaymentMethod())) {
                        return transactionService.processVnPayPayment(requestDTO, webRequest);
                } else if ("zalopay".equalsIgnoreCase(requestDTO.getPaymentMethod())) {
                        return transactionService.processZaloPayPayment(requestDTO, webRequest);
                } else {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                        .body(ApiResponse.badRequest("Invalid payment method",
                                                        webRequest.getRequest().getRequestURI()));
                }
        }

        @GetMapping("/{id}")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Transaction>> getTransactionById(@PathVariable String id,
                        ServletWebRequest webRequest) {

                LOGGER.info("GET transaction by id: {}", id);
                Transaction transaction = transactionService.getTransactionById(id);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(ApiResponse.success("Transaction retrieved successfully",
                                                transaction, webRequest.getRequest().getRequestURI()));
        }



        // Get all transactions of a user
        @GetMapping("/user/{userId}")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Page<Transaction>>> getTransactionByUser(@PathVariable String userId,
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest webRequest) {

                LOGGER.info("GET all transaction of user by user id {}", userId);
                Page<Transaction> transactions = transactionService.getTransactionByUser(userId, pageable);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(ApiResponse.success("User Transactions retrieved successfully",
                                                transactions, webRequest.getRequest().getRequestURI()));
        }

        @GetMapping("/all")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Page<Transaction>>> getAllTransaction( 
                @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                ServletWebRequest request) {

                LOGGER.info("GET all transaction with pagination: {}", pageable);
                Page<Transaction> transactions = transactionService.getAllTransaction(pageable);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(ApiResponse.success("All transactions retrieved successfully",
                                                transactions, request.getRequest().getRequestURI()));
        }

        @GetMapping("/search")
        public ResponseEntity<ApiResponse<Page<Transaction>>> searchTrans(
                        @Parameter(description = "Search keyword", required = true) @RequestParam String keyword,
                        @Parameter(description = "Pagination parameters") @PageableDefault(size = 20) Pageable pageable,
                        ServletWebRequest request) {
                LOGGER.info("GET /api/v1/transaction/search?keyword={}", keyword);
                Page<Transaction> transactions = transactionService.searchTrans(keyword, pageable);
                return ResponseEntity.status(HttpStatus.OK)
                                .body(ApiResponse.success("Search Trans retrieved successfully",transactions, request.getRequest().getRequestURI()));
        }

        // @GetMapping("/status/{status}")
        // @PutMapping("/{id}")

        @DeleteMapping("/{id}")
        @ResponseStatus(HttpStatus.NO_CONTENT) // success without payload response
        public ResponseEntity<ApiResponse<String>> deleteTransaction(@PathVariable String id,
                        ServletWebRequest webRequest) {

                LOGGER.info("DELETE transaction by id: {}", id);
                transactionService.deleteTransaction(id);
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(ApiResponse
                                .no_content("Transaction " + id + " has been deleted.",
                                                webRequest.getRequest().getRequestURI()));
        }

        @PostMapping("/transfer")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Boolean>> transferTransaction(
                        @Parameter(description = "Transaction details to create", required = true, schema = @Schema(implementation = TransferRequestDTO.class)) @Valid @RequestBody TransferRequestDTO requestDTO,
                        ServletWebRequest webRequest) {

                LOGGER.info("POST:Creating transaction: {}", requestDTO);

                return ResponseEntity.status(HttpStatus.OK)
                                .body(ApiResponse.success("Transaction retrieved successfully",
                                                transactionService.transferTransaction(requestDTO.getFromAccountId(),
                                                                requestDTO.getToAccountId(), requestDTO.getAmount(),
                                                                requestDTO.getProductId()),
                                                webRequest.getRequest().getRequestURI()));

        }

        @PostMapping("/withdraw")
        @ResponseStatus(HttpStatus.OK)
        public ResponseEntity<ApiResponse<Boolean>> withdrawTransaction(
                        @Parameter(description = "Transaction details to create", required = true, schema = @Schema(implementation = WithdrawRequestDTO.class)) @Valid @RequestBody WithdrawRequestDTO requestDTO,
                        ServletWebRequest webRequest) {

                LOGGER.info("POST:Creating transaction: {}", requestDTO);

                return ResponseEntity.status(HttpStatus.OK)
                                .body(ApiResponse.success("Transaction retrieved successfully",
                                                transactionService.withdrawTransaction(requestDTO.getAccountId(),
                                                                requestDTO.getAmount()),
                                                webRequest.getRequest().getRequestURI()));
        }
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponse<Transaction>> getTransactionById(@PathVariable String id,
                                                                       ServletWebRequest webRequest) {

        LOGGER.info("GET transaction by id: {}", id);
        Transaction transaction = transactionService.getTransactionById(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Transaction retrieved successfully",
                        transaction, webRequest.getRequest().getRequestURI()));
    }

    // Get all transactions of a user
    @GetMapping("/user/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactionByUser(@PathVariable String userId,
                                                                               ServletWebRequest webRequest) {

        LOGGER.info("GET all transaction of user by user id {}", userId);
        List<Transaction> transactions = transactionService.getTransactionByUser(userId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("User Transactions retrieved successfully",
                        transactions, webRequest.getRequest().getRequestURI()));
    }

    // @GetMapping("/status/{status}")
    // @PutMapping("/{id}")

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // success without payload response
    public ResponseEntity<ApiResponse<String>> deleteTransaction(@PathVariable String id,
                                                                 ServletWebRequest webRequest) {

        LOGGER.info("DELETE transaction by id: {}", id);
        transactionService.deleteTransaction(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(ApiResponse
                .no_content("Transaction " + id + " has been deleted.",
                        webRequest.getRequest().getRequestURI()));
    }

    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponse<Boolean>> transferTransaction(
            @Parameter(description = "Transaction details to create", required = true, schema = @Schema(implementation = TransferRequestDTO.class)) @Valid @RequestBody TransferRequestDTO requestDTO,
            ServletWebRequest webRequest) {

        LOGGER.info("POST:Creating transaction: {}", requestDTO);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Transaction retrieved successfully",
                        transactionService.transferTransaction(requestDTO.getFromAccountId(), requestDTO.getFromAccountWalletAddress(),
                                requestDTO.getToAccountId(), requestDTO.getToAccountWalletAddress(), requestDTO.getAmount(),
                                requestDTO.getProductId(), requestDTO.getVerifyType(), requestDTO.getVerifyString()),
                        webRequest.getRequest().getRequestURI()));

    }

    @PostMapping("/withdraw")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponse<Boolean>> withdrawTransaction(
            @Parameter(description = "Transaction details to create", required = true, schema = @Schema(implementation = WithdrawRequestDTO.class)) @Valid @RequestBody WithdrawRequestDTO requestDTO,
            ServletWebRequest webRequest) {

        LOGGER.info("POST:Creating transaction: {}", requestDTO);

        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Transaction retrieved successfully",
                        transactionService.withdrawTransaction(requestDTO.getAccountId(), requestDTO.getAccountWalletAddress(),
                                requestDTO.getAmount(), requestDTO.getVerifyType(), requestDTO.getVerifyString()),
                        webRequest.getRequest().getRequestURI()));

    }

    @GetMapping("/processedWithdraw")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<ApiResponse<Boolean>> processedWithdraw(
            @Parameter(description = "transactionId") @RequestParam String transactionId,
            @Parameter(description = "status") @RequestParam boolean accepted,
            ServletWebRequest request
    ){
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Processed Withdraw successfully",
                transactionService.processWithdraw(transactionId, accepted),
                        request.getRequest().getRequestURI()));
    }

}
