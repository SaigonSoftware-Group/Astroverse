<<<<<<< HEAD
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
=======
package com.account.account_service.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.account.account_service.exceptions.business.DuplicateResourceException;
import com.account.account_service.exceptions.business.ResourceNotFoundException;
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

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public <T, D> T save(D roleReqDTO, Class<T> responseType) {
        LOGGER.info("Creating new role");
        //
        RoleEntity roleReq = modelMapper.map(roleReqDTO, RoleEntity.class);
        roleReq.setRoleId(sequenceGeneratorService.generateSequence("role"));
        //
        if (roleRepository.existsByRoleName(roleReq.getRoleName())) {
            throw new DuplicateResourceException(RoleEntity.class, "roleName", roleReq.getRoleName());
        }
        if (roleRepository.existsByRoleId(roleReq.getRoleId())) {
            throw new DuplicateResourceException(RoleEntity.class, "roleId", roleReq.getRoleId());
        }
        //
        RoleEntity roleRes = roleRepository.save(roleReq);
        return modelMapper.map(roleRes, responseType);
    }

    @Override
    public <T> List<T> findAll(Class<T> responseType) {
        LOGGER.info("Fetching all roles");
        try {
            return roleRepository.findAll()
                    .stream()
                    .map(role -> modelMapper.map(role, responseType))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.error("Error fetching all roles", e);
            throw new DatabaseException("Failed to fetch all roles");
        }
    }

    @Override
    public <T, D> T update(D roleDTO, Class<T> responseType) {
        RoleEntity role = modelMapper.map(roleDTO, RoleEntity.class);
        LOGGER.info("Updating role with ID: {}", role.getRoleId());

        if (!roleRepository.existsByRoleId(role.getRoleId())) {
            throw new ResourceNotFoundException("Role not found");
        }
        if (!roleRepository.existsByRoleName(role.getRoleName())) {
            throw new ResourceNotFoundException("RoleName not found");
        }

        RoleEntity newRole = roleRepository.save(role.getRoleId(), role);
        return modelMapper.map(newRole, responseType);
    }

    @Override
    public <T> T findOneByRoleId(String roleId, Class<T> responseType) {
        LOGGER.info("Fetching role by ID: {}", roleId);
        try {
            Optional<RoleEntity> role = roleRepository.findOneByRoleId(roleId);
            if (role.isPresent()) {
                return modelMapper.map(role.get(), responseType);
            }
            // how to handle this case?
            return null;
        } catch (Exception e) {
            LOGGER.error("Error fetching role by ID: {}", roleId, e);
            throw new DatabaseException("Failed to fetch role by ID");
        }
    }

    @Override
    public <T> List<T> findManyByRoleNameContain(String keyword, Class<T> responseType) {
        try {
            return roleRepository.findManyByRoleNameContaining(keyword)
                    .stream()
                    .map(role -> modelMapper.map(role, responseType))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            LOGGER.error("Error fetching role by keyword: {}", keyword, e);
            throw new DatabaseException("Failed to fetch roles by keyword");
        }
    }

    @Override
    public <T> Page<T> findByRoleNameContaining(String keyword, Pageable pageable, Class<T> responseType) {
        try {
            return roleRepository.findManyByRoleNameContaining(keyword, pageable)
                    .map(role -> modelMapper.map(role, responseType));
        } catch (Exception e) {
            LOGGER.error("Error fetching role by keyword: {}", keyword, e);
            throw new DatabaseException("Failed to fetch roles by keyword");
        }
    }

    @Override
    public <T> Page<T> findAll(Pageable pageable, Class<T> responseType) {
        try {
            return roleRepository.findAll(pageable)
                    .map(role -> modelMapper.map(role, responseType));
        } catch (Exception e) {
            LOGGER.error("Error fetching all roles", e);
            throw new DatabaseException("Failed to fetch all roles");
        }
    }

    @Override
    public <T> T findOneByRoleName(String roleName, Class<T> responseType) {
        try {
            Optional<RoleEntity> role = roleRepository.findOneByRoleName(roleName);
            if (role.isPresent()) {
                return modelMapper.map(role.get(), responseType);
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
            long current = roleRepository.count();
            roleRepository.deleteAll();
            return current - roleRepository.count();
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

}
>>>>>>> feat/be/VERSE-4
