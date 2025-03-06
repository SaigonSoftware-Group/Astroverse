package com.account.account_service.services;

import com.account.account_service.dtos.request.RoleRequestDTO;
import com.account.account_service.dtos.response.RoleResponseDTO;

public interface RoleService {
    // Create
    RoleResponseDTO save(RoleRequestDTO roleDTO);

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