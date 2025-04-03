package com.account.account_service.repositories;

import java.util.Optional;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.account.account_service.models.VerificationTokenEntity;

@Repository
public interface TokenRepository extends MongoRepository<VerificationTokenEntity, ObjectId> {
    Optional<VerificationTokenEntity> findOneByAccountId(String accountId);
    Optional<VerificationTokenEntity> findOneByVerificationToken(String verificationToken);

    void deleteByAccountId(String accountId);
}
