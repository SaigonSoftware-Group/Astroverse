package com.account.account_service.services;

import java.sql.Date;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.account.account_service.dtos.request.AccountFullCreateReqDTO;
import com.account.account_service.dtos.request.AccountFullUpdateReqDTO;

public interface AccountService {
    <T> T save(AccountFullCreateReqDTO accountDTO, Class<T> responseType);

    <T> T update(AccountFullUpdateReqDTO accountDTO, Class<T> responseType);

    <T> Page<T> findAll(Pageable pageable, Class<T> responseType);

    <T> Page<T> findByUsernameContaining(String keyword, Pageable pageable, Class<T> responseType);

    <T> Page<T> findByEmailContaining(String keyword, Pageable pageable, Class<T> responseType);

    <T> Page<T> findByCreatedBetween(Date from, Date to, Pageable pageable,
            Class<T> responseType);

    <T> Page<T> findByRoleIdListContaining(String roleId, Pageable pageable, Class<T> responseType);

    <T> T findOneByAccountId(String accountId, Class<T> responseType);

    <T> T findOneByUsername(String username, Class<T> responseType);

    <T> T findOneByEmail(String email, Class<T> responseType);

    boolean deleteByUsername(String username);

    boolean deleteByEmail(String email);

    boolean deleteByAccountId(String accountId);

    long deleteAll();

}
