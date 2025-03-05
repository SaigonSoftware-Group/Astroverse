package com.account.account_service.services;

import com.account.account_service.dtos.RoleDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoleService {
    // Create
    RoleDTO save(RoleDTO roleDTO);

    // Read
    // List<RoleDTO> findAll();
    // List<RoleDTO> findManyByRoleNameContain(String keyword);

    // RoleDTO findOneById(String id);
    // RoleDTO findOneByRoleId(String roleId);
    // RoleDTO findOneByRoleName(String roleName);

    // Page<RoleDTO> findByRoleNameContaining(String keyword, Pageable pageable);

    // // Update
    // RoleDTO update(String id, RoleDTO roleDTO);

    // // Delete
    // long deleteAll();
    // long deleteOneById(String id);
    // void deleteByRoleName(String roleName);

    // // Validation
    // boolean existsByRoleName(String roleName);
}