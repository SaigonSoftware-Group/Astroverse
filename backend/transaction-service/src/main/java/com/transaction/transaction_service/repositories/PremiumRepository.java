package com.transaction.transaction_service.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.transaction.transaction_service.models.benefit.Premium;

@Repository
public interface PremiumRepository extends MongoRepository<Premium, String> {
    
}
