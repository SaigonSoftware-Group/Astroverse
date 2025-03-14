package com.transaction.transaction_service.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.transaction.transaction_service.responses.ApiResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.transaction.transaction_service.dtos.requests.TransactionRequestDTO;
import com.transaction.transaction_service.dtos.responses.TransactionResponseDTO;
import com.transaction.transaction_service.models.transaction.Transaction;
import com.transaction.transaction_service.service.TransactionService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/transaction")
@RequiredArgsConstructor
@Tag(name = "Transaction", description = "The Transaction API")
public class TransactionController {
    
    // when Spring Boot creates a instance of TransactionController, it will inject an instance of TransactionService
    @Autowired // used to automatically inject dependencies into a Spring bean
    private final TransactionService transactionService;


    @PostMapping("/checkout")
    public ApiResponse<TransactionResponseDTO> createTransaction(@Parameter(description = "Transaction details to create", required = true, schema = @Schema(implementation = TransactionRequestDTO.class)) @Valid @RequestBody TransactionRequestDTO request) {
        TransactionResponseDTO response = transactionService.createTransaction(request);
        return new ApiResponse<>(true, "Transaction processed successfully", response);
    }

    @GetMapping("/{id}")
    public ApiResponse<Transaction> getTransactionById(@PathVariable String id){
        Transaction transaction = transactionService.getTransactionById(id);
        return new ApiResponse<>(true, "Transaction retrieved successfully", transaction);
    }

    // Get all transactions of a user
    @GetMapping("/user/{userId}")
    public ApiResponse<List<Transaction>> getTransactionByUser(@PathVariable String userId){
        List<Transaction> transactions = transactionService.getTransactionByUser(userId);
        return new ApiResponse<>(true, "User Transactions retrieved successfully", transactions);
    }


    @GetMapping("/status/{status}")
    public ApiResponse<List<Transaction>> getTransactionsByStatus(@PathVariable String status) {
        List<Transaction> transactions = transactionService.getTransactionsByStatus(status);
        return new ApiResponse<>(true, "Transactions by status retrieved", transactions);
    }

    @PutMapping("/{id}")
    public ApiResponse<Transaction> updateTransaction(@PathVariable String id, @RequestParam String status) {
        Transaction transaction = transactionService.updateTransaction(id, status);
        return new ApiResponse<>(true, "Transaction updated", transaction);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteTransaction(@PathVariable String id) {
        transactionService.deleteTransaction(id);
        return new ApiResponse<>(true, "Transaction deleted", "Transaction " + id + " has been deleted.");
    }
}
