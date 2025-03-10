package com.account.account_service.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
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

    Page<RoleEntity> findManyByRoleNameContaining(String keyword, Pageable pageable);
    Page<RoleEntity> findAll(Pageable pageable);

    List<RoleEntity> findManyByRoleNameContaining(String keyword);
    List<RoleEntity> findAll();
    
    @Query(value = "{'roleId' : ?0}")
    RoleEntity save(String roleId, RoleEntity roleEntity);

    // RoleEntity findAndUpdateByRoleId(String roleId, RoleEntity roleEntity);
    
    @Query(value ="{'roleId' : ?0}", delete = true)
    long deleteByRoleId(String roleId);

    @Query(value = "{'roleName' : ?0}", delete = true)
    long deleteByRoleName(String roleName);
    
    boolean existsByRoleName(String roleName);    
}
