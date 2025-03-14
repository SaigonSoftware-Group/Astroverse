<<<<<<< HEAD
package com.account.account_service.services.impl;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.account.account_service.dtos.AccountDTO;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.services.AccountService;

import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Override
    public AccountDTO save(AccountDTO accountDTO) {
        return new AccountDTO(accountRepository.save(accountDTO.toAccountEntity()));
    }

    @Override
    public List<AccountDTO> findAll() {
        return accountRepository.findAll().stream().map(AccountDTO::new).toList();
    }

    @Override
    public List<AccountDTO> findManyByAliasContain(String keyword) {
        return accountRepository.findManyByAliasContain(keyword).stream().map(AccountDTO::new).toList();
    }

    @Override
    public AccountDTO findOneById(String id) {
        try {
            return new AccountDTO(accountRepository.findOneById(new ObjectId(id)));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public AccountDTO findOneByUserName(String username) {
        AccountEntity account = accountRepository.findOneByUsername(username);
        return account == null ? null : new AccountDTO(account);
    }

    @Override
    public AccountDTO findOneByEmail(String email) {
        AccountEntity account = accountRepository.findOneByEmail(email);
        return account == null ? null : new AccountDTO(account);
    }

    @Override
    public long deleteAll() {
        return accountRepository.deleteAll();
    }

    @Override
    public AccountDTO update(String id, AccountDTO accountDTO) {
        return new AccountDTO(accountRepository.update(new ObjectId(id), accountDTO.toAccountEntity()));
    }

}
=======
package com.account.account_service.services.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.account.account_service.dtos.request.AccountCreateReqDTO;
import com.account.account_service.dtos.request.AccountLoginReqDTO;
import com.account.account_service.dtos.response.AccountCreateResDTO;
import com.account.account_service.dtos.response.AccountLoginResDTO;
import com.account.account_service.dtos.response.AccountResDTO;
import com.account.account_service.exceptions.business.DuplicateResourceException;
import com.account.account_service.exceptions.business.ResourceNotFoundException;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.repositories.RoleRepository;
import com.account.account_service.services.AccountService;
import com.account.account_service.services.SequenceGeneratorServiceClient;
import com.account.account_service.utils.HashUtil;
import com.account.account_service.utils.JwtUtil;
import com.netflix.discovery.shared.Pair;

@Service
public class AccountServiceImpl implements AccountService {
    private static final Logger LOGGER = Logger.getLogger(AccountServiceImpl.class.getName());

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private SequenceGeneratorServiceClient sequenceGeneratorService;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public AccountCreateResDTO save(AccountCreateReqDTO accountDTO) {
        LOGGER.info("Creating new account with username: " + accountDTO.getUsername());
        AccountEntity accountEntity = accountDTO.toAccountEntity();
        accountEntity.setAccountId(sequenceGeneratorService.generateSequence("account"));
        LOGGER.info("hashedPassword: " + accountEntity.getPassword());

        if (accountRepository.existsByUsername(accountEntity.getUsername())
                || accountRepository.existsByEmail(accountEntity.getEmail())
                || accountRepository.existsByAccountId(accountEntity.getAccountId())) {
            throw new DuplicateResourceException(AccountEntity.class, "username", accountEntity.getUsername());
        }

        for (String roleId : accountEntity.getRoleIdList()) {
            if (!roleRepository.existsByRoleId(roleId)) {
                throw new ResourceNotFoundException("roleId not found: " + roleId);
            }
        }

        AccountEntity savedAccount = accountRepository.save(accountEntity);
        return new AccountCreateResDTO(savedAccount);
    }

    @Override
    public AccountCreateResDTO update(String accountId, AccountCreateReqDTO accountDTO) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    @Override
    public Page<AccountCreateResDTO> findAll(Pageable pageable) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    @Override
    public Page<AccountCreateResDTO> findByUsernameContaining(String keyword, Pageable pageable) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByUsernameContaining'");
    }

    @Override
    public Page<AccountCreateResDTO> findByEmailContaining(String keyword, Pageable pageable) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByEmailContaining'");
    }

    @Override
    public Page<AccountCreateResDTO> findByCreatedBetween(String from, String to, Pageable pageable) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByCreatedBetween'");
    }

    @Override
    public Page<AccountCreateResDTO> findByRoleIdListContaining(String roleId, Pageable pageable) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByRoleIdListContaining'");
    }

    @Override
    public AccountCreateResDTO findOneByAccountId(String accountId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findOneByAccountId'");
    }

    @Override
    public <T> T findOneByUsername(String username, Class<T> responseTypeDTO) {
        AccountEntity account = accountRepository.findOneByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with username: " + username));

        return modelMapper.map(account, responseTypeDTO);
    }

    @Override
    public AccountCreateResDTO findOneByEmail(String email) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findOneByEmail'");
    }

    @Override
    public boolean deleteByUsername(String username) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteByUsername'");
    }

    @Override
    public boolean deleteByEmail(String email) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteByEmail'");
    }

    @Override
    public boolean deleteByAccountId(String accountId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteByAccountId'");
    }

    @Override
    public long deleteAll() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteAll'");
    }

    @Override
    public <T> T login(AccountLoginReqDTO accountDTO, Class<T> responseType) {
        String username = accountDTO.getUsername();
        String password = accountDTO.getPassword();

        AccountEntity account = accountRepository.findOneByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with username: " + username));

        if (!HashUtil.verifyPassword(password, account.getPassword())) {
            throw new ResourceNotFoundException("Invalid password for username: " + username);
        }

        // Get role names from the roleRepository
        List<String> roleNames = new ArrayList<>();
        for (String roleId : account.getRoleIdList()) {
            roleRepository.findOneByRoleId(roleId).ifPresent(role -> roleNames.add(role.getRoleName()));
        }

        // Generate tokens
        String accessToken = JwtUtil.generateAccessToken(
                account.getAccountId(),
                roleNames);
        String refreshToken = JwtUtil.generateRefreshToken(account.getAccountId());

        // Get token expiry dates from JwtUtil or calculate them
        Date accessTokenExpiry = new Date(System.currentTimeMillis() + JwtUtil.getAccessTokenValidity());
        Date refreshTokenExpiry = new Date(System.currentTimeMillis() + JwtUtil.getRefreshTokenValidity());

        // Create a DTO with all required fields
        AccountLoginResDTO tokenPair = new AccountLoginResDTO(
                accessToken,
                refreshToken,
                accessTokenExpiry,
                refreshTokenExpiry,
                roleNames);

        return modelMapper.map(tokenPair, responseType);
    }

}
>>>>>>> feat/be/VERSE-4
