package com.account.account_service.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.account.account_service.dtos.request.RoleRequestDTO;
import com.account.account_service.dtos.request.RoleUpdateReqDTO;
import com.account.account_service.dtos.response.RoleResponseDTO;

public interface RoleService {
    // Create
    RoleResponseDTO save(RoleRequestDTO roleDTO);

    // Read
    List<RoleResponseDTO> findAll();
    List<RoleResponseDTO> findManyByRoleNameContain(String keyword);

    Page<RoleResponseDTO> findByRoleNameContaining(String keyword, Pageable pageable);
    Page<RoleResponseDTO> findAll(Pageable pageable);

    RoleResponseDTO findOneByRoleId(String roleId);
    RoleResponseDTO findOneByRoleName(String roleName);

    // Update
    RoleResponseDTO update(String roleId, RoleUpdateReqDTO roleDTO);

    // Delete
    long deleteAll();
    boolean deleteOneByRoleId(String roleId);
    boolean deleteOneByRoleName(String roleName);

    // Validation
    boolean existsByRoleName(String roleName);
}