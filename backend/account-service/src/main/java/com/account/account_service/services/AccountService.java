<<<<<<< HEAD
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
=======
package com.account.account_service.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.account.account_service.dtos.request.AccountCreateReqDTO;
import com.account.account_service.dtos.request.AccountLoginReqDTO;
import com.account.account_service.dtos.response.AccountCreateResDTO;

public interface AccountService {
    AccountCreateResDTO save(AccountCreateReqDTO accountDTO);

    <T> T login(AccountLoginReqDTO accountDTO, Class<T> responseType);

    AccountCreateResDTO update(String accountId, AccountCreateReqDTO accountDTO);

    Page<AccountCreateResDTO> findAll(Pageable pageable);

    Page<AccountCreateResDTO> findByUsernameContaining(String keyword, Pageable pageable);
    Page<AccountCreateResDTO> findByEmailContaining(String keyword, Pageable pageable);
    Page<AccountCreateResDTO> findByCreatedBetween(String from, String to, Pageable pageable);
    Page<AccountCreateResDTO> findByRoleIdListContaining(String roleId, Pageable pageable);

    AccountCreateResDTO findOneByAccountId(String accountId);
    <T> T findOneByUsername(String username, Class<T> responseType);
    AccountCreateResDTO findOneByEmail(String email);

    boolean deleteByUsername(String username);
    boolean deleteByEmail(String email);
    boolean deleteByAccountId(String accountId);

    long deleteAll();
    
}
>>>>>>> feat/be/VERSE-4
