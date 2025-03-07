package com.transaction.transaction_service.service;


import com.transaction.transaction_service.dtos.requests.TransactionRequestDTO;
import com.transaction.transaction_service.dtos.responses.TransactionResponseDTO;
import com.transaction.transaction_service.exceptions.TransactionException;
import com.transaction.transaction_service.models.transaction.Transaction;
import com.transaction.transaction_service.repositories.TransactionRepository;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class TransactionService {
    
    private final TransactionRepository transactionRepository;

    @Transactional
    public TransactionResponseDTO createTransaction(TransactionRequestDTO request){


        Transaction transaction = Transaction.builder()
            .userId(request.getUserId())
            .totalAmount(request.getTotalAmount())
            .status(request.getStatus())
            .paymentStatus(request.getPaymentStatus())
            .paymentMethod(request.getPaymentMethod())
            .createAt(LocalDateTime.now())
            .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        return new TransactionResponseDTO(savedTransaction.getId(), savedTransaction.getUserId(), savedTransaction.getStatus());

    }

    public Transaction getTransactionById(String id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionException("Transaction not found with id: " + id));
    }

    public List<Transaction> getTransactionByUser(String userId){
        return transactionRepository.findByUserId(userId);
    }

    public List<Transaction> getTransactionsByStatus(String status) {
        return transactionRepository.findByStatus(status);
    }

    @Transactional
    public Transaction updateTransaction(String id, String status) {
        Transaction transaction = getTransactionById(id);
        transaction.setStatus(status);
        return transactionRepository.save(transaction);
    }

    @Transactional
    public void deleteTransaction(String id) {
        Transaction transaction = getTransactionById(id);
        transactionRepository.delete(transaction);
    }
}
