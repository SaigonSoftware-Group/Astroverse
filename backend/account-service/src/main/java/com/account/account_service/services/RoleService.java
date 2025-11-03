package com.account.account_service.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RoleService {
    // Create
    <T, D> T save(D roleDTO, Class<T> responseType);

    // Read
    <T> List<T> findAll(Class<T> responseType);

    <T> List<T> findManyByRoleNameContain(String keyword, Class<T> responseType);

    <T> Page<T> findByRoleNameContaining(String keyword, Pageable pageable, Class<T> responseType);

    <T> Page<T> findAll(Pageable pageable, Class<T> responseType);

    <T> T findOneByRoleId(String roleId, Class<T> responseType);

    <T> T findOneByRoleName(String roleName, Class<T> responseType);

    // Update
    <T, D> T update(D roleDTO, Class<T> responseType);

    // Delete
    long deleteAll();

    boolean deleteOneByRoleId(String roleId);

    boolean deleteOneByRoleName(String roleName);
}
