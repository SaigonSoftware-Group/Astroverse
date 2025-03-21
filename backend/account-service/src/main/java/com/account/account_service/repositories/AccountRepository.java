package com.account.account_service.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import com.account.account_service.enums.AccountStatus;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.models.dependence.WalletEntity;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends MongoRepository<AccountEntity, ObjectId> {
    
    Page<AccountEntity> findByAliasContaining(String keyword, Pageable pageable);
    Page<AccountEntity> findByUsernameContaining(String keyword, Pageable pageable);
    Page<AccountEntity> findByEmailContaining(String keyword, Pageable pageable);
    Page<AccountEntity> findByCreatedBetween(Date from, Date to, Pageable pageable);
    Page<AccountEntity> findByRoleIdListContaining(String roleId, Pageable pageable);

    Optional<AccountEntity> findOneByAccountId(String accountId);
    Optional<AccountEntity> findOneByUsername(String username);
    Optional<AccountEntity> findOneByEmail(String email);
    
    @Query(value = "{'accountId' : ?0}")
    void save(String accountId, AccountEntity accountEntity);
    
    void deleteByUsername(String username);
    void deleteByEmail(String email);
    void deleteByAccountId(String accountId);
    
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByAccountId(String accountId);
    
    List<AccountEntity> findByRoleIdListContaining(ObjectId roleId);
    List<AccountEntity> findByWalletMeteorBalanceGreaterThan(Long balance);

    WalletEntity getWalletByAccountId(String accountId);

    long countByStatus(AccountStatus status);
}
