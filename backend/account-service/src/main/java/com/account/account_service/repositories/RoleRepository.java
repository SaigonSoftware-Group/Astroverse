package com.account.account_service.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import com.account.account_service.models.RoleEntity;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends MongoRepository<RoleEntity, ObjectId> {
    // save() is already provided by MongoRepository
    // findAll() is already provided by MongoRepository
    
    // Find operations
    Optional<RoleEntity> findById(ObjectId id);
    Optional<RoleEntity> findByName(String name);
    List<RoleEntity> findByNameContaining(String keyword);
    
    // Update operation
    @Query("{ '_id' : ?0 }")
    @Update("{ '$set' : ?1 }")
    UpdateResult updateById(ObjectId id, RoleEntity roleEntity);
    
    // Delete operations
    void deleteById(ObjectId id);
    // deleteAll() is already provided by MongoRepository
    
    // Existence checks
    boolean existsByName(String name);
    
    // Count operations
    long countByName(String name);
}
