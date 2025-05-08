package com.account.account_service.services;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.account.account_service.exceptions.business.ResourceNotFoundException;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.services.impl.AccountServiceImpl;

@Service
public class ContentToAccountService {
  private static final Logger LOGGER = LoggerFactory.getLogger(AccountServiceImpl.class);
  @Autowired
  private AccountRepository accountRepository;

  public Boolean addRatingToAccount(String accountId, String ratingId) {
    AccountEntity account = accountRepository.findOneByAccountId(accountId)
        .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    // Implement the logic to add a rating to an account
    if (account.getRateList() == null) {
      account.setRateList(new ArrayList<>());
    }
    account.getRateList().add(ratingId);
    accountRepository.save(account);
    return true; // Placeholder return value
  }

  public Boolean deleteRatingFromAccount(String accountId, String ratingId) {
    // Implement the logic to remove a rating from an account
    AccountEntity account = accountRepository.findOneByAccountId(accountId)
        .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    LOGGER.info("Account found: {}", account);
    LOGGER.info("Rating ID: {}", ratingId);
    LOGGER.info("Account's rating list: {}", account.getRateList());
    if (account.getRateList().contains(ratingId)) {
      account.getRateList().remove(ratingId);
    }
    accountRepository.save(account);
    return true; // Placeholder return value
  }
  public List<AccountEntity> getAccountInfos(List<String> accountIds) {
    List<AccountEntity> accounts = new ArrayList<>();
    for (String accountId : accountIds) {
      AccountEntity account = accountRepository.findOneByAccountId(accountId)
          .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
      accounts.add(account);
    }
    return accounts;
  }
}
