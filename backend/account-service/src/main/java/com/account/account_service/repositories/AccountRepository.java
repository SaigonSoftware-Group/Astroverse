package com.account.account_service.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import com.account.account_service.enums.AccountStatus;
import com.account.account_service.models.AccountEntity;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends MongoRepository<AccountEntity, ObjectId> {
    // save() is already provided by MongoRepository
    
    // Custom queries using method naming conventions
    List<AccountEntity> findByAliasContaining(String keyword);
    
    Optional<AccountEntity> findById(ObjectId id);
    Optional<AccountEntity> findByUsername(String username);
    Optional<AccountEntity> findByEmail(String email);
    
    // Custom update operations using @Query
    @Query("{ '_id' : ?0 }")
    @Update("{ '$set' : ?1 }")
    UpdateResult updateById(ObjectId id, AccountEntity accountEntity);
    
    // Delete operations
    DeleteResult deleteByUsername(String username);
    DeleteResult deleteByEmail(String email);
    // deleteAll() is already provided by MongoRepository
    
    // Additional useful methods
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    
    // Find accounts by role
    List<AccountEntity> findByRoleIdListContaining(ObjectId roleId);
    
    // Count accounts by status
    long countByStatus(AccountStatus status);
}
