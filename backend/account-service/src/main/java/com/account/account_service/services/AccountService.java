package com.account.account_service.services;

import java.sql.Date;
import java.util.Map;

import com.account.account_service.dtos.request.PincodeEnableReqDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    Map<String, Object> addHistory(String accountId, String novelId, String chapterId);

    Map<String, Object> like(String accountId, String novelId);

    Map<String, Object> unlike(String accountId, String novelId);

    Map<String, Object> ratedList(String accountId);

    Page<Map<String, Object>> watchedList(String accountId, Pageable pageable);
    
    Page<Map<String, String>> likedList(String accountId, Pageable pageable);

    String getEncryptedShare(String verifyType, String accountId);

    boolean addBoughtChapter(String accountId, String chapterId);

    boolean updatePremiumState(String accountId, Boolean state);

    boolean deleteByUsername(String username);

    boolean deleteByEmail(String email);

    boolean deleteByAccountId(String accountId);

    boolean setPincode(String accountId, PincodeEnableReqDTO dto);

    long deleteAll();

}
