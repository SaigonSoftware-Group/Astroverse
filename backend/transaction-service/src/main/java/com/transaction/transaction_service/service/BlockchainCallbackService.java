package com.transaction.transaction_service.service;

import com.transaction.transaction_service.enums.Legitimate;
import com.transaction.transaction_service.models.transaction.Transaction;
import com.transaction.transaction_service.repositories.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BlockchainCallbackService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BlockchainCallbackService.class);

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    public void verify(String transactionId){
        Transaction transaction = transactionService.getTransactionByTransId(transactionId);
        transaction.setLegitimate(Legitimate.VERIFIED);
        transactionRepository.save(transaction);
    }
}
