package com.account.account_service.services;

import java.sql.Date;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.account.account_service.dtos.request.AccountFullCreateReqDTO;
import com.account.account_service.dtos.request.AccountFullUpdateReqDTO;

public interface AccountService {
    <T> T save(AccountFullCreateReqDTO accountDTO, Class<T> responseType);

    <T> T update(AccountFullUpdateReqDTO accountDTO, Class<T> responseType);

    <T> T modifyBalance(String accountId, Integer amount, Class<T> responseType);

    <T> Page<T> findAll(Pageable pageable, Class<T> responseType);

    <T> Page<T> findByUsernameContaining(String keyword, Pageable pageable, Class<T> responseType);

    <T> Page<T> findByEmailContaining(String keyword, Pageable pageable, Class<T> responseType);

    <T> Page<T> findByCreatedBetween(Date from, Date to, Pageable pageable,
            Class<T> responseType);

    <T> Page<T> findByRoleIdListContaining(String roleId, Pageable pageable, Class<T> responseType);

    <T> T findOneByAccountId(String accountId, Class<T> responseType);

    <T> T findOneByUsername(String username, Class<T> responseType);

    <T> T findOneByEmail(String email, Class<T> responseType);

    boolean addBoughtChapter(String accountId, String chapterId);

    boolean deleteByUsername(String username);

    // String uploadImage(MultipartFile file);

    boolean deleteByEmail(String email);

    boolean deleteByAccountId(String accountId);

    long deleteAll();

}
