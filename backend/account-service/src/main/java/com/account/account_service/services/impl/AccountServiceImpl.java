package com.account.account_service.services.impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.account.account_service.dtos.request.AccountFullCreateReqDTO;
import com.account.account_service.dtos.request.AccountFullUpdateReqDTO;
import com.account.account_service.exceptions.business.DuplicateResourceException;
import com.account.account_service.exceptions.business.ResourceNotFoundException;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.services.AccountService;
import com.account.account_service.services.EmailService;
import com.account.account_service.services.S3Service;
import com.account.account_service.services.SequenceGeneratorService;
import com.account.account_service.utils.HashUtil;

@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AccountServiceImpl.class);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private SequenceGeneratorService sequenceGeneratorService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private S3Service s3Service;

    @Override
    public <T> T save(AccountFullCreateReqDTO accountDTO, Class<T> responseType) {
        LOGGER.info("Creating new account");

        //
        if (accountRepository.existsByUsername(accountDTO.getUsername())) {
            throw new DuplicateResourceException(AccountEntity.class, "username", accountDTO.getUsername());
        }
        if (accountRepository.existsByEmail(accountDTO.getEmail())) {
            throw new DuplicateResourceException(AccountEntity.class, "email", accountDTO.getEmail());
        }
        //
        AccountEntity accountEntity = modelMapper.map(accountDTO, AccountEntity.class);
        accountEntity.setAccountId(sequenceGeneratorService.generateSequence("account"));
        // pwd will be generated randomly and send via email to user with email
        String rawPassword = HashUtil.generateRandomPassword();
        accountEntity.setPassword(HashUtil.hashPassword(rawPassword));

        // send email to user
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendPasswordEmail(
                        accountEntity.getEmail(),
                        accountEntity.getUsername(),
                        rawPassword);
            } catch (Exception e) {
                LOGGER.error("Failed to send verification email: " + e.getMessage());
            }
        });

        //
        AccountEntity accountRes = accountRepository.save(accountEntity);
        return modelMapper.map(accountRes, responseType);
    }

    @Override
    public <T> T update(AccountFullUpdateReqDTO accountDTO, Class<T> responseType) {
        LOGGER.info("Updating account with ID: {}", accountDTO.getAccountId());

        // Get existing account
        AccountEntity existingAccount = accountRepository.findOneByAccountId(accountDTO.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // Check uniqueness constraints, but only if values have changed
        if (!existingAccount.getUsername().equals(accountDTO.getUsername()) &&
                accountRepository.existsByUsername(accountDTO.getUsername())) {
            throw new DuplicateResourceException(AccountEntity.class, "username", accountDTO.getUsername());
        }

        if (!existingAccount.getEmail().equals(accountDTO.getEmail()) &&
                accountRepository.existsByEmail(accountDTO.getEmail())) {
            throw new DuplicateResourceException(AccountEntity.class, "email", accountDTO.getEmail());
        }

        // Upload directly to S3

        // Get the public URL

        // Use ModelMapper to map properties from DTO to entity
        modelMapper.map(accountDTO, existingAccount);

        // Set additional properties
        existingAccount.setUpdated(new Date());
        existingAccount.setPassword(HashUtil.hashPassword(accountDTO.getPassword()));

        // Save and return
        AccountEntity saved = accountRepository.save(existingAccount);
        return modelMapper.map(saved, responseType);
    }

    @Override
    public <T> T modifyBalance(String accountId, Integer amount, Class<T> responseType) {
        LOGGER.info("Depositing {} to account with ID: {}", amount, accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            // Long currentBalance = account.getWallet().getBalance();
            Long currentBalance = account.getBalance();
            if (currentBalance + amount < 0) {
                throw new IllegalArgumentException("Insufficient funds");
            }
            // account.getWallet().setBalance(account.getWallet().getBalance() + amount);
            account.setBalance(currentBalance + amount);
            AccountEntity updatedAccount = accountRepository.save(account);
            // return modelMapper.map(updatedAccount.getWallet().getBalance(),
            // responseType);
            return modelMapper.map(updatedAccount.getBalance(), responseType);
        } catch (Exception e) {
            LOGGER.error("Error depositing to account with ID: {}", accountId, e);
            throw new ResourceNotFoundException("Failed to deposit to account");
        }
    }

    @Override
    public <T> Page<T> findAll(Pageable pageable, Class<T> responseType) {
        LOGGER.info("Fetching all accounts");
        try {
            // ! iam pretty sure this will cause error because of modelMapper will not
            // ! understand the context and how to convert btw DTO and Entity
            Page<AccountEntity> accounts = accountRepository.findAll(pageable);

            accounts.forEach(account -> {
                LOGGER.info("Account before map: {}", account);
            });

            accounts.map(account -> modelMapper.map(account, responseType));

            accounts.forEach(account -> {
                LOGGER.info("Account after map: {}", account);
            });

            return accountRepository.findAll(pageable)
                    .map(account -> modelMapper.map(account, responseType));
        } catch (Exception e) {
            LOGGER.error("Error fetching all accounts", e);
            throw new ResourceNotFoundException("Failed to fetch all accounts");
        }
    }

    @Override
    public <T> Page<T> findByUsernameContaining(String keyword, Pageable pageable, Class<T> responseType) {
        LOGGER.info("Fetching accounts by username containing: {}", keyword);
        try {
            return accountRepository.findByUsernameContaining(keyword, pageable)
                    .map(account -> modelMapper.map(account, responseType));
        } catch (Exception e) {
            LOGGER.error("Error fetching accounts by username containing: {}", keyword, e);
            throw new ResourceNotFoundException("Failed to fetch accounts by username containing");
        }
    }

    @Override
    public <T> Page<T> findByEmailContaining(String keyword, Pageable pageable, Class<T> responseType) {
        LOGGER.info("Fetching accounts by email containing: {}", keyword);
        try {
            return accountRepository.findByEmailContaining(keyword, pageable)
                    .map(account -> modelMapper.map(account, responseType));
        } catch (Exception e) {
            LOGGER.error("Error fetching accounts by email containing: {}", keyword, e);
            throw new ResourceNotFoundException("Failed to fetch accounts by email containing");
        }
    }

    @Override
    public <T> Page<T> findByCreatedBetween(java.sql.Date from, java.sql.Date to, Pageable pageable,
            Class<T> responseType) {
        LOGGER.info("Fetching accounts created between: {} and {}", from, to);
        try {
            return accountRepository.findByCreatedBetween(from, to, pageable)
                    .map(account -> modelMapper.map(account, responseType));
        } catch (Exception e) {
            LOGGER.error("Error fetching accounts created between: {} and {}", from, to, e);
            throw new ResourceNotFoundException("Failed to fetch accounts created between");
        }
    }

    @Override
    public <T> Page<T> findByRoleIdListContaining(String roleId, Pageable pageable,
            Class<T> responseType) {
        LOGGER.info("Fetching accounts by role ID containing: {}", roleId);
        try {
            return accountRepository.findByRoleIdListContaining(roleId, pageable)
                    .map(account -> modelMapper.map(account, responseType));
        } catch (Exception e) {
            LOGGER.error("Error fetching accounts by role ID containing: {}", roleId, e);
            throw new ResourceNotFoundException("Failed to fetch accounts by role ID containing");
        }
    }

    @Override
    public <T> T findOneByAccountId(String accountId, Class<T> responseType) {
        LOGGER.info("Fetching account by ID: {}", accountId);
        AccountEntity account = accountRepository.findOneByAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        return modelMapper.map(account, responseType);
    }

    @Override
    public <T> T findOneByUsername(String username, Class<T> responseType) {
        LOGGER.info("Fetching account by username: {}", username);
        try {
            AccountEntity account = accountRepository.findOneByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            return modelMapper.map(account, responseType);
        } catch (Exception e) {
            LOGGER.error("Error fetching account by username: {}", username, e);
            throw new ResourceNotFoundException("Failed to fetch account by username");
        }
    }

    @Override
    public <T> T findOneByEmail(String email, Class<T> responseType) {
        LOGGER.info("Fetching account by email: {}", email);
        try {
            AccountEntity account = accountRepository.findOneByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            return modelMapper.map(account, responseType);
        } catch (Exception e) {
            LOGGER.error("Error fetching account by email: {}", email, e);
            throw new ResourceNotFoundException("Failed to fetch account by email");
        }
    }

    @Override
    public boolean deleteByUsername(String username) {
        LOGGER.info("Deleting account by username: {}", username);
        try {
            AccountEntity account = accountRepository.findOneByUsername(username)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            accountRepository.delete(account);
            return true;
        } catch (Exception e) {
            LOGGER.error("Error deleting account by username: {}", username, e);
            throw new ResourceNotFoundException("Failed to delete account by username");
        }
    }

    @Override
    public boolean deleteByEmail(String email) {
        LOGGER.info("Deleting account by email: {}", email);
        try {
            AccountEntity account = accountRepository.findOneByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            accountRepository.delete(account);
            return true;
        } catch (Exception e) {
            LOGGER.error("Error deleting account by email: {}", email, e);
            throw new ResourceNotFoundException("Failed to delete account by email");
        }
    }

    @Override
    public boolean deleteByAccountId(String accountId) {
        LOGGER.info("Deleting account by ID: {}", accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            accountRepository.delete(account);
            return true;
        } catch (Exception e) {
            LOGGER.error("Error deleting account by ID: {}", accountId, e);
            throw new ResourceNotFoundException("Failed to delete account by ID");
        }
    }

    @Override
    public long deleteAll() {
        LOGGER.info("Deleting all accounts");
        try {
            long current = accountRepository.count();
            accountRepository.deleteAll();
            return current - accountRepository.count();
        } catch (Exception e) {
            LOGGER.error("Error deleting all accounts", e);
            throw new ResourceNotFoundException("Failed to delete all accounts");
        }
    }

    @Override
    public boolean addBoughtChapter(String accountId, String chapterId) {
        LOGGER.info("Adding bought chapter {} to account with ID: {}", chapterId, accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            List<String> boughtChapters = account.getBoughtList();
            if (boughtChapters.contains(chapterId)) {
                LOGGER.warn("Chapter {} already bought by account with ID: {}", chapterId, accountId);
                return false;
            }
            boughtChapters.add(chapterId);
            account.setBoughtList(boughtChapters);
            accountRepository.save(account);
            return true;
        } catch (Exception e) {
            LOGGER.error("Error adding bought chapter to account with ID: {}", accountId, e);
            return false;
        }
    }

    /*
     * this function will upload image to s3 and return the url that can access
     */
    // @Override
    // public String uploadImage(MultipartFile file) {
    //     LOGGER.info("Uploading image to S3");
    //     try {
    //         String originalFilename = file.getOriginalFilename();
    //         String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

    //         String fileKey = "image/" + UUID.randomUUID() + "." + extension;

    //         s3Service.uploadFile(fileKey, file.getInputStream(), file.getContentType());

    //         return s3Service.getPublicUrl(fileKey);
    //     } catch (Exception e) {
    //         LOGGER.error("Error uploading image to S3", e);
    //         throw new RuntimeException("Failed to upload image to S3", e);
    //     }
    // }
}