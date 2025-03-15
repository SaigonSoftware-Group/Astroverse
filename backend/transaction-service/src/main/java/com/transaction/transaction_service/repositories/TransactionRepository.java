package com.transaction.transaction_service.repositories;


import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.transaction.transaction_service.models.transaction.Transaction;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByUserId(String userId);
    List<Transaction> findByStatus(String novelId);
    Transaction findByTransactionId(String transactionId);
} 
