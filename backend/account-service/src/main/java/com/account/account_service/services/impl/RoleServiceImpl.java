package com.account.account_service.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.account.account_service.dtos.request.RoleRequestDTO;
import com.account.account_service.dtos.request.RoleUpdateReqDTO;
import com.account.account_service.dtos.response.RoleResponseDTO;
import com.account.account_service.exceptions.business.DuplicateResourceException;
import com.account.account_service.exceptions.technical.DatabaseException;
import com.account.account_service.models.RoleEntity;
import com.account.account_service.repositories.RoleRepository;
import com.account.account_service.services.RoleService;
import com.account.account_service.services.SequenceGeneratorServiceClient;

@Service
public class RoleServiceImpl implements RoleService {
    private static final Logger LOGGER = LoggerFactory.getLogger(RoleServiceImpl.class);

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private SequenceGeneratorServiceClient sequenceGeneratorService;

    @Override
    public RoleResponseDTO save(RoleRequestDTO roleReqDTO) {
        LOGGER.info("Creating new role with name: {}", roleReqDTO.getRoleName());

        try {
            //
            RoleEntity roleReq = roleReqDTO.toRoleEntity();
            roleReq.setRoleId(sequenceGeneratorService.generateSequence("role"));
            //
            RoleEntity roleRes = roleRepository.save(roleReq);
            return new RoleResponseDTO(roleRes);
        } catch (DuplicateKeyException e) {
            LOGGER.error("Duplicate role name: {}", roleReqDTO.getRoleName(), e);
            throw new DuplicateResourceException(RoleEntity.class, "roleName", roleReqDTO.getRoleName());
        } catch (Exception e) {
            LOGGER.error("Unexpected error while saving role: {}", roleReqDTO.getRoleName(), e);
            throw new DatabaseException("Failed to save role");
        }
    }

    @Override
    public List<RoleResponseDTO> findAll() {
        LOGGER.info("Fetching all roles");
        try {
            return roleRepository.findAll()
                    .stream()
                    .map(RoleResponseDTO::new)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.error("Error fetching all roles", e);
            throw new DatabaseException("Failed to fetch all roles");
        }
    }

    @Override
    public RoleResponseDTO update(RoleUpdateReqDTO roleDTO) {
        LOGGER.info("Updating role with ID: {}", roleDTO.getRoleId());

        try {
            RoleEntity role = roleRepository.save(roleDTO.getRoleId(), roleDTO.toRoleEntity());
            return new RoleResponseDTO(role);
        } catch (Exception e) {
            LOGGER.error("Error updating role with ID: {}", roleDTO.getRoleId(), e);
            throw new DatabaseException("Failed to update role");
        }
    }

    @Override
    public RoleResponseDTO findOneByRoleId(String roleId) {
        LOGGER.info("Fetching role by ID: {}", roleId);
        try {
            Optional<RoleEntity> role = roleRepository.findOneByRoleId(roleId);
            if (role.isPresent()) {
                return new RoleResponseDTO(role.get());
            }
            // how to handle this case?
            return null;
        } catch (Exception e) {
            LOGGER.error("Error fetching role by ID: {}", roleId, e);
            throw new DatabaseException("Failed to fetch role by ID");
        }
    }

    @Override
    public List<RoleResponseDTO> findManyByRoleNameContain(String keyword) {
        try {
            return roleRepository.findManyByRoleNameContaining(keyword)
                    .stream()
                    .map(RoleResponseDTO::new)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.error("Error fetching role by keyword: {}", keyword, e);
            throw new DatabaseException("Failed to fetch roles by keyword");
        }
    }

    @Override
    public Page<RoleResponseDTO> findByRoleNameContaining(String keyword, Pageable pageable) {
        try {
            return roleRepository.findManyByRoleNameContaining(keyword, pageable)
                    .map(RoleResponseDTO::new);
        } catch (Exception e) {
            LOGGER.error("Error fetching role by keyword: {}", keyword, e);
            throw new DatabaseException("Failed to fetch roles by keyword");
        }
    }

    @Override
    public Page<RoleResponseDTO> findAll(Pageable pageable) {
        try {
            return roleRepository.findAll(pageable)
                    .map(RoleResponseDTO::new);
        } catch (Exception e) {
            LOGGER.error("Error fetching all roles", e);
            throw new DatabaseException("Failed to fetch all roles");
        }
    }

    @Override
    public RoleResponseDTO findOneByRoleName(String roleName) {
        try {
            Optional<RoleEntity> role = roleRepository.findOneByRoleName(roleName);
            if (role.isPresent()) {
                return new RoleResponseDTO(role.get());
            }
            // how to handle this case?
            return null;
        } catch (Exception e) {
            LOGGER.error("Error fetching role by name: {}", roleName, e);
            throw new DatabaseException("Failed to fetch role by name");
        }
    }

    @Override
    public long deleteAll() {
        try {
            roleRepository.deleteAll();
            return roleRepository.count();
        } catch (Exception e) {
            LOGGER.error("Error deleting all roles", e);
            throw new DatabaseException("Failed to delete all roles");
        }
    }

    @Override
    public boolean deleteOneByRoleId(String roleId) {
        try {
            if (roleRepository.deleteByRoleId(roleId) > 0) {
                LOGGER.info("Deleted role(s) by ID: {}", roleId);
                return true;
            }
            return false;
        } catch (Exception e) {
            LOGGER.error("Error deleting role by ID: {}", roleId, e);
            throw new DatabaseException("Failed to delete role by ID");
        }
    }

    @Override
    public boolean deleteOneByRoleName(String roleName) {
        try {
            LOGGER.info("Deleted role(s) by name: {}", roleName);
            if (roleRepository.deleteByRoleName(roleName) > 0) {
                return true;
            }
            return false;
        } catch (Exception e) {
            LOGGER.error("Error deleting role by name: {}", roleName, e);
            throw new DatabaseException("Failed to delete role by name");
        }
    }

    @Override
    public boolean existsByRoleName(String roleName) {
        try {
            return roleRepository.existsByRoleName(roleName);
        } catch (Exception e) {
            LOGGER.error("Error checking role existence by name: {}", roleName, e);
            throw new DatabaseException("Failed to check role existence by name");
        }
    }

}