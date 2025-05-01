package com.account.account_service.implTest;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.junit.jupiter.api.Assertions;

import com.account.account_service.models.AccountEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.services.impl.AccountServiceImpl;

@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {
    
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private AccountServiceImpl accountServiceImpl;
    
    @Test
    void testFindAccountById_Success() {
        // Arrange
        String accountId = "ACC0000000";
        AccountEntity mockAccount = new AccountEntity();
        mockAccount.setAccountId(accountId);
        mockAccount.setUsername("masterduy");
        mockAccount.setEmail("duynguyen0308dn@gmail.com");
        mockAccount.setAlias("Duy Nguyen");
        mockAccount.setCreated(new java.util.Date());
        mockAccount.setUpdated(new java.util.Date());
        mockAccount.setLastLogin(new java.util.Date());
        mockAccount.setExp(0L);
        mockAccount.setStatus(com.account.account_service.enums.AccountStatus.ACTIVE);
        mockAccount.setIsPremium(false);
        mockAccount.setOldPasswordList(new java.util.ArrayList<>());
        mockAccount.setBoughtList(new java.util.ArrayList<>());
        mockAccount.setGender(com.account.account_service.enums.Gender.MALE);


        System.out.println("Mock Account: " + mockAccount);
        Mockito.when(accountRepository.findOneByAccountId(accountId)).thenReturn(Optional.of(mockAccount));
        Mockito.when(modelMapper.map(mockAccount, AccountEntity.class)).thenReturn(mockAccount);
        // Act
        AccountEntity result = accountServiceImpl.findOneByAccountId(accountId, AccountEntity.class);
        System.out.println("Result Account: " + result);
        
        // Assert
        Assertions.assertNotNull(result);
        // Assertions.assertEquals(accountId, result.getAccountId());
    }
}
