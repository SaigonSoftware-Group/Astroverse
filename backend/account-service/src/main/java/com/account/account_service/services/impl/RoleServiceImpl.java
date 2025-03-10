package com.account.account_service.services.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.account.account_service.dtos.request.RoleRequestDTO;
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
        } catch (DuplicateKeyException e){
            LOGGER.error("Duplicate role name: {}", roleReqDTO.getRoleName(), e);
            throw new DuplicateResourceException(RoleEntity.class, "roleName" , roleReqDTO.getRoleName());
        } catch (Exception e) {
            LOGGER.error("Unexpected error while saving role: {}", roleReqDTO.getRoleName(), e);
            throw new DatabaseException("Failed to save role");
        }
    }

    // @Override
    // public List<RoleDTO> findAll() {
    // LOGGER.info("Fetching all roles");
    // try {
    // return roleRepository.findAll()
    // .stream()
    // .map(RoleDTO::new)
    // .collect(Collectors.toList());
    // } catch (Exception e) {
    // LOGGER.error("Error fetching all roles", e);
    // throw new RoleServiceException("Failed to fetch roles", e);
    // }
    // }

    // @Override
    // public RoleDTO update(String id, RoleDTO roleDTO) {
    // LOGGER.info("Updating role with ID: {}", id);
    // try {
    // if (!roleRepository.existsById(new ObjectId(id))) {
    // throw new RoleNotFoundException("Role not found with id: " + id);
    // }

    // // Check if updated name conflicts with existing role
    // if (!roleDTO.name().equals(findOneById(id).name()) &&
    // existsByRoleName(roleDTO.name())) {
    // throw new DuplicateRoleException("Role name '" + roleDTO.name() + "' already
    // exists");
    // }

    // RoleEntity updatedRole = roleRepository.save(roleDTO.toRoleEntity());
    // LOGGER.info("Role updated successfully: {}", id);
    // return new RoleDTO(updatedRole);
    // } catch (RoleNotFoundException | DuplicateRoleException e) {
    // LOGGER.warn(e.getMessage());
    // throw e;
    // } catch (Exception e) {
    // LOGGER.error("Error updating role: {}", id, e);
    // throw new RoleServiceException("Failed to update role", e);
    // }
    // }

    // @Override
    // public long deleteAll() {
    // LOGGER.warn("Deleting all roles - this operation cannot be undone");
    // try {
    // roleRepository.deleteAll();
    // long count = roleRepository.count();
    // LOGGER.info("All roles deleted successfully. Remaining count: {}", count);
    // return count;
    // } catch (Exception e) {
    // LOGGER.error("Error deleting all roles", e);
    // throw new RoleServiceException("Failed to delete all roles", e);
    // }
    // }

    // @Override
    // public List<RoleDTO> findManyByRoleNameContain(String keyword) {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method
    // 'findManyByRoleNameContain'");
    // }

    // @Override
    // public RoleDTO findOneById(String id) {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method
    // 'findOneById'");
    // }

    // @Override
    // public RoleDTO findOneByRoleId(String roleId) {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method
    // 'findOneByRoleId'");
    // }

    // @Override
    // public RoleDTO findOneByRoleName(String roleName) {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method
    // 'findOneByRoleName'");
    // }

    // @Override
    // public Page<RoleDTO> findByRoleNameContaining(String keyword, Pageable
    // pageable) {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method
    // 'findByRoleNameContaining'");
    // }

    // @Override
    // public long deleteOneById(String id) {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method
    // 'deleteOneById'");
    // }

    // @Override
    // public void deleteByRoleName(String roleName) {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method
    // 'deleteByRoleName'");
    // }

    // @Override
    // public boolean existsByRoleName(String roleName) {
    // // TODO Auto-generated method stub
    // throw new UnsupportedOperationException("Unimplemented method
    // 'existsByRoleName'");
    // }
}