package com.account.account_service.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import com.account.account_service.models.RoleEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends MongoRepository<RoleEntity, ObjectId> {

    // Find operations
    Optional<RoleEntity> findOneByRoleId(String roleId);
    Optional<RoleEntity> findOneByRoleName(String roleName);
    List<RoleEntity> findByRoleNameContaining(String keyword);
    
    @Query("{ '_id' : ?0 }")
    @Update("{ '$set' : ?1 }")
    void updateByRoleId(String roleId, RoleEntity roleEntity);
    
    void deleteByRoleId(String id);
    void deleteByRoleName(String roleName);
    
    boolean existsByRoleName(String roleName);    
}
