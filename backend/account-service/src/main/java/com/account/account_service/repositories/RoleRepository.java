package com.account.account_service.repositories;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import com.account.account_service.models.RoleEntity;

import java.util.List;

@Repository
public interface RoleRepository {
    RoleEntity save(RoleEntity roleEntity);

    List<RoleEntity> findAll();
    List<RoleEntity> findManyByRoleNameContain(String keyword);

    RoleEntity findOneById(ObjectId id);
    RoleEntity findOneByRoleName(String name);
    RoleEntity updateOneById(ObjectId id, RoleEntity roleEntity);

    long deleteOneById(ObjectId id);
    long deleteAll();
}
