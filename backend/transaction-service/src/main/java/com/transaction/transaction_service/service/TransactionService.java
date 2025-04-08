package com.transaction.transaction_service.service;

import com.transaction.transaction_service.controllers.VNPayController;
import com.transaction.transaction_service.controllers.ZaloPayController;
import com.transaction.transaction_service.dtos.requests.TransactionRequestDTO;
import com.transaction.transaction_service.dtos.responses.TransactionResponseDTO;
import com.transaction.transaction_service.dtos.responses.VnPayResponseDTO;
import com.transaction.transaction_service.dtos.responses.ZaloPayResponseDTO;
import com.transaction.transaction_service.events.TransactionStatusEvent;
import com.transaction.transaction_service.exceptions.TransactionException;
import com.transaction.transaction_service.models.transaction.Transaction;
import com.transaction.transaction_service.repositories.TransactionRepository;

import com.transaction.transaction_service.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.ServletWebRequest;

@Transactional
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    @Autowired
    private VNPayController vnPayController;

    @Autowired
    private ZaloPayController zaloPayController;

    @Autowired
    private AccountGrpcService accountGrpcService;

    public TransactionResponseDTO createTransaction(TransactionRequestDTO request) {
        Transaction transaction = Transaction.builder()
                .userId(request.getUserId())
                .amount(request.getAmount())
                .status("PENDING")
                .paymentMethod(request.getPaymentMethod())
                .createAt(LocalDateTime.now())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        return new TransactionResponseDTO(savedTransaction.getUserId(), savedTransaction.getStatus());
    }

    @EventListener
    public void handleTransactionEvent(TransactionStatusEvent event) {

        System.out.println("Updated Status!!!!");

        String transactionId = event.getTransactionId();
        String status = event.getStatus();

        this.updateTransaction(transactionId, status);
    }

    public ResponseEntity<ApiResponse<TransactionResponseDTO>> processVnPayPayment(
            TransactionRequestDTO requestDTO, ServletWebRequest webRequest) {

        // create record into database
        TransactionResponseDTO transactionResponseDTO = this.createTransaction(requestDTO);

        // Call VNPAY API via VNPayController
        HttpServletRequest req = webRequest.getRequest();
        VnPayResponseDTO vnPayResponse = vnPayController.createPaymentTransaction(requestDTO, req);

        if (vnPayResponse != null && "SUCCESS".equals(vnPayResponse.getStatus())) {

            transactionResponseDTO.setUrl(vnPayResponse.getUrl());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created("Transaction created successfully", transactionResponseDTO,
                            webRequest.getRequest().getRequestURI()));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("VNPAY payment failed", webRequest.getRequest().getRequestURI()));
        }
    }

    public ResponseEntity<ApiResponse<TransactionResponseDTO>> processZaloPayPayment(
            TransactionRequestDTO requestDTO, ServletWebRequest webRequest) {

        // create record into database
        TransactionResponseDTO transactionResponseDTO = this.createTransaction(requestDTO);

        // Call ZALOPAY API via ZaloPayController
        HttpServletRequest req = webRequest.getRequest();
        ZaloPayResponseDTO zaloPayResponse = zaloPayController.createPaymentTransaction(requestDTO);

        if (zaloPayResponse != null && "SUCCESS".equals(zaloPayResponse.getStatus())) {

            transactionResponseDTO.setUrl(zaloPayResponse.getUrl());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created("Transaction created successfully", transactionResponseDTO,
                            webRequest.getRequest().getRequestURI()));

        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("ZALOPAY payment failed", webRequest.getRequest().getRequestURI()));
        }
    }

    public Transaction getTransactionById(String id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionException("Transaction not found with id: " + id));
    }

    public Transaction getTransactionByTransId(String id) {
        return transactionRepository.findByTransactionId(id);
    }

    public List<Transaction> getTransactionByUser(String userId) {
        return transactionRepository.findByUserId(userId);
    }

    public List<Transaction> getTransactionsByStatus(String status) {
        return transactionRepository.findByStatus(status);
    }

    public Transaction updateTransaction(String id, String status) {
        Transaction transaction = getTransactionByTransId(id);
        transaction.setStatus(status);
        return transactionRepository.save(transaction);
    }

    @Transactional
    public void deleteTransaction(String id) {
        Transaction transaction = getTransactionById(id);
        transactionRepository.delete(transaction);
    }

    public boolean transferTransaction(String fromAccountId, String toAccountId, Long amount) {
        Long fromAccountBalance = accountGrpcService.getAccountBalance(fromAccountId);

        if (fromAccountBalance < amount) {
            throw new TransactionException("Insufficient balance for account: " + fromAccountId);
        }
        try {
            boolean transferStatus = accountGrpcService.transfer(fromAccountId, toAccountId, amount);
            Transaction transaction = Transaction.builder()
                    .userId(fromAccountId)
                    .toAccoountId(toAccountId)
                    .amount(Integer.valueOf(amount.toString()))
                    .status("COMPLETE")
                    .paymentMethod("METEOR")
                    .createAt(LocalDateTime.now())
                    .build();
            
            if (!transferStatus) {
                // throw new TransactionException("Transfer failed");
                return false;
            }

            transactionRepository.save(transaction);
            return true;

        } catch (Exception e) {
            // throw new TransactionException("Transfer failed: " + e.getMessage());
            return false;
        }
    }
}
