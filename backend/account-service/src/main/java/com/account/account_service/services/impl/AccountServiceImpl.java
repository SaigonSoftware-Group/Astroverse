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
