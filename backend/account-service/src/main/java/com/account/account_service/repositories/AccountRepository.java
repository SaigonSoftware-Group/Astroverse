package com.account.account_service.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.account.account_service.models.AccountEntity;

import java.util.List;

@Repository
public interface AccountRepository extends MongoRepository<AccountEntity, ObjectId> {
    AccountEntity save(AccountEntity accountEntity);
    AccountEntity update(ObjectId id, AccountEntity accountEntity);

    List<AccountEntity> findAll();
    List<AccountEntity> findManyByAliasContain(String keyword);

    AccountEntity findOneById(ObjectId id);
    AccountEntity findOneByUsername(String username);
    AccountEntity findOneByEmail(String email);
    AccountEntity updateOneById(ObjectId id, AccountEntity accountEntity);

    long deleteOneById(ObjectId id);
    long deleteAll();
}
