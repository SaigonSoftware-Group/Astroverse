package com.account.account_service.services;

import com.account.account_service.dtos.AccountDTO;

import java.util.List;

public interface AccountService {
    AccountDTO save(AccountDTO accountDTO);
    AccountDTO update(String id, AccountDTO accountDTO);

    List<AccountDTO> findAll();
    List<AccountDTO> findManyByAliasContain(String keyword);

    AccountDTO findOneById(String id);
    AccountDTO findOneByUserName(String name);
    AccountDTO findOneByEmail(String email);

    long deleteAll();
}
