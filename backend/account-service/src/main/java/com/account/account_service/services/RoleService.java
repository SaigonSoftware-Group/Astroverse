package com.account.account_service.services;

import com.account.account_service.dtos.RoleDTO;

import java.util.List;

public interface RoleService {
    RoleDTO save(RoleDTO roleDTO);
    RoleDTO update(String id, RoleDTO roleDTO);

    List<RoleDTO> findAll();
    List<RoleDTO> findManyByRoleNameContain(String keyword);

    RoleDTO findOneById(String id);
    RoleDTO findOneByRoleName(String name);

    long deleteAll();
    long deleteOneById(String id);
}
