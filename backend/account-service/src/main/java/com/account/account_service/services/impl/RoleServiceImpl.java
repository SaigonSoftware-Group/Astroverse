package com.account.account_service.services.impl;

import java.util.List;

import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.account.account_service.dtos.RoleDTO;
import com.account.account_service.exceptions.DuplicateException;
import com.account.account_service.models.RoleEntity;
import com.account.account_service.repositories.RoleRepository;
import com.account.account_service.services.RoleService;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;
    private static final Logger LOGGER = LoggerFactory.getLogger(RoleServiceImpl.class);

    @Override
    public RoleDTO save(RoleDTO roleDTO) {
        try {
            return new RoleDTO(roleRepository.save(roleDTO.toRoleEntity()));
        } catch (DuplicateException e) {
            LOGGER.warn("Duplicate role creation attempted: {}", roleDTO.name());
            return null;
        } catch (Exception e) {
            LOGGER.error("Failed to save role in service layer: {}", roleDTO.name(), e);
            return null;
        }
    }

    @Override
    public RoleDTO update(String id, RoleDTO roleDTO) {
        try {
            return new RoleDTO(roleRepository.updateOneById(new ObjectId(id), roleDTO.toRoleEntity()));
        } catch (DuplicateException e) {
            LOGGER.warn("Duplicate role update attempted: {}", roleDTO.name());
            return null;
        } catch (IllegalArgumentException e) {
            LOGGER.error("Failed to save role in service layer: {}", roleDTO.name(), e);
            return null;
        }
    }

    @Override
    public List<RoleDTO> findAll() {
        return roleRepository.findAll().stream().map(RoleDTO::new).toList();
    }

    @Override
    public List<RoleDTO> findManyByRoleNameContain(String keyword) {
        return roleRepository.findManyByRoleNameContain(keyword).stream().map(RoleDTO::new).toList();
    }

    @Override
    public RoleDTO findOneById(String id) {
        try {
            return new RoleDTO(roleRepository.findOneById(new ObjectId(id)));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public RoleDTO findOneByRoleName(String name) {
        RoleEntity role = roleRepository.findOneByRoleName(name);
        return role == null ? null : new RoleDTO(role);
    }

    @Override
    public long deleteAll() {
        return roleRepository.deleteAll();
    }

    @Override
    public long deleteOneById(String id) {
        try {
            return roleRepository.deleteOneById(new ObjectId(id));
        } catch (IllegalArgumentException e) {
            return 0;
        }
    }



}
