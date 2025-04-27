package com.transaction.transaction_service.repositories;


import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import com.transaction.transaction_service.models.transaction.Transaction;

import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByUserId(String userId);
    List<Transaction> findByStatus(String novelId);
    Page<Transaction> findByUserId(String userId, Pageable pageable);
    Transaction findByTransactionId(String transactionId);

    @Query(value = "{ $or: [ { 'userId': { $regex: ?0, $options: 'i' } }, { 'transactionId': { $regex: ?1, $options: 'i' } } ] }")
    Page<Transaction> findByTransactionIdContainingOrUserIdContaining(String userId, String transactionId, Pageable pageable);
} 
