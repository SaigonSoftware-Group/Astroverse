package com.account.account_service.services.impl;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import com.account.account_service.dtos.request.PincodeEnableReqDTO;
import com.account.account_service.utils.BlockchainUtil;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;

import com.account.account_service.dtos.request.AccountFullCreateReqDTO;
import com.account.account_service.dtos.request.AccountFullUpdateReqDTO;
import com.account.account_service.exceptions.business.DuplicateResourceException;
import com.account.account_service.exceptions.business.ResourceNotFoundException;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.models.dependence.BasicInfoEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.services.AccountService;
import com.account.account_service.services.ContentGrpcClientService;
import com.account.account_service.services.EmailService;
import com.account.account_service.services.SequenceGeneratorService;
import com.account.account_service.utils.HashUtil;
import com.astro.shared.grpc.Rating;

import jakarta.xml.bind.DatatypeConverter;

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
    private ContentGrpcClientService contentGrpcClientService;

    // @Autowired
    // private S3Service s3Service;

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
        BasicInfoEntity basic = existingAccount.getBasicInfo();
        basic.setAvatarPath(accountDTO.getUploadAvatarPath());
        basic.setBackgroundPath(accountDTO.getUploadBackgroundPath());
        existingAccount.setBasicInfo(basic);
        if (accountDTO.getPassword() != null) {
            existingAccount.setPassword(HashUtil.hashPassword(accountDTO.getPassword()));
        }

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
    public boolean setPincode(String accountId, PincodeEnableReqDTO dto) {
        try {
            AccountEntity account = findOneByAccountId(accountId, AccountEntity.class);

            account.setPinCodeEnable(true);

            byte[] pinCodeShare = DatatypeConverter.parseHexBinary(BlockchainUtil.decryptShare(account.getEncryptedPinCode(), dto.getPassword()));
            
            account.setEncryptedPinCode(BlockchainUtil.encryptShare(pinCodeShare,dto.getPincode()));

            accountRepository.save(account);
            return true;

        } catch (Exception e){
            return false;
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

    @Override
    public boolean updatePremiumState(String accountId, Boolean state) {
        LOGGER.info("Updating premium state for account with ID: {}", accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            account.setIsPremium(state);
            accountRepository.save(account);
            return true;
        } catch (Exception e) {
            LOGGER.error("Error updating premium state for account with ID: {}", accountId, e);
            return false;
        }
    }

    @Override
    public Map<String, Object> addHistory(String accountId, String novelId, String chapterId) {
        LOGGER.info("Adding watched chapter {} to account with ID: {}", chapterId, accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

            boolean isChapterExist = contentGrpcClientService.isChapterExist(novelId, chapterId);
            if (!isChapterExist) {
                LOGGER.warn("Chapter {} does not exist", chapterId);
                return Map.of("status", "chapter_not_exist");
            }
            List<Map<String, Pair<String,Long>>> watchedList = account.getHistoryList();
            String key = novelId;

            long currentTime = new Date().getTime();

            Optional<Map<String, Pair<String,Long>>> existingEntry = watchedList.stream()
                    .filter(map -> map.containsKey(key))
                    .findFirst();
            if (existingEntry.isPresent()) {
                existingEntry.get().put(key, Pair.of(chapterId, currentTime)); // update the value
            } else {
                watchedList.add(Map.of(key, Pair.of(chapterId, currentTime))); // add new map with the key-value
            }

            account.setHistoryList(watchedList);
            accountRepository.save(account);
            return Map.of("status", Pair.of("watched", key));
        } catch (Exception e) {
            LOGGER.error("Error adding watched chapter to account with ID: {}", accountId, e);
            return Map.of("status", "error");
        }
    }

    @Override
    public Map<String, Object> like(String accountId, String novelId) {
        LOGGER.info("Adding liked novel {} to account with ID: {}", novelId, accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

            boolean isNovelExist = contentGrpcClientService.isNovelExist(novelId);
            if (!isNovelExist) {
                LOGGER.warn("Novel {} does not exist", novelId);
                return Map.of("status", "novel_not_exist");
            }

            List<String> likedList = account.getFavList();
            if (likedList.contains(novelId)) {
                LOGGER.warn("Novel {} already liked by account with ID: {}", novelId, accountId);
                return Map.of("status", "already_liked");
            }

            likedList.add(novelId);
            account.setFavList(likedList);
            accountRepository.save(account);
            return Map.of("status", Pair.of("liked", novelId));
        } catch (Exception e) {
            LOGGER.error("Error adding liked novel to account with ID: {}", accountId, e);
            return Map.of("status", "error");
        }
    }

    @Override
    public Map<String, Object> unlike(String accountId, String novelId) {
        LOGGER.info("Removing liked novel {} from account with ID: {}", novelId, accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

            boolean isNovelExist = contentGrpcClientService.isNovelExist(novelId);
            if (!isNovelExist) {
                LOGGER.warn("Novel {} does not exist", novelId);
                return Map.of("status", "novel_not_exist");
            }

            List<String> likedList = account.getFavList();
            if (!likedList.contains(novelId)) {
                LOGGER.warn("Novel {} not liked by account with ID: {}", novelId, accountId);
                return Map.of("status", "not_liked");
            }

            likedList.remove(novelId);
            account.setFavList(likedList);
            accountRepository.save(account);
            return Map.of("status", Pair.of("unliked", novelId));
        } catch (Exception e) {
            LOGGER.error("Error removing liked novel from account with ID: {}", accountId, e);
            return Map.of("status", "error");
        }
    }

    /*
     * Page<Map<String, Object>> watchedList(String accountId, Pageable pageable)
     * ordered by time
     * 
     */
    @Override
    public Page<Map<String, Object>> watchedList(String accountId, Pageable pageable) {
        LOGGER.info("Fetching watched list for account with ID: {}", accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

            List<Map<String, Pair<String,Long>>> watchedList = account.getHistoryList();
            List<Map<String, Object>> result = watchedList.stream()
                    .map(map -> {
                        String key = map.keySet().iterator().next();
                        Pair<String, Long> value = map.get(key);
                        Map<String, Object> resultMap = new HashMap<>();
                        resultMap.put("novelId", key);
                        resultMap.put("chapterId", value.getFirst());
                        resultMap.put("time", value.getSecond());
                        return resultMap;
                    })
                    .collect(Collectors.toList());

            // Sort the result by time
            result.sort((o1, o2) -> Long.compare((Long) o2.get("time"), (Long) o1.get("time")));

            // Paginate the result
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), result.size());
            return new PageImpl<>(result.subList(start, end), pageable, result.size());
        } catch (Exception e) {
            LOGGER.error("Error fetching watched list for account with ID: {}", accountId, e);
            throw new ResourceNotFoundException("Failed to fetch watched list");
        }

    }

    /*
     * Page<Map<String, String>> likedList(String accountId, Pageable pageable)
     */
    @Override
    public Page<Map<String, String>> likedList(String accountId, Pageable pageable) {
        LOGGER.info("Fetching liked list for account with ID: {}", accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

            List<String> likedList = account.getFavList();
            List<Map<String, String>> result = likedList.stream()
                    .map(novelId -> Map.of("novelId", novelId))
                    .collect(Collectors.toList());

            // Paginate the result
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), result.size());
            return new PageImpl<>(result.subList(start, end), pageable, result.size());
        } catch (Exception e) {
            LOGGER.error("Error fetching liked list for account with ID: {}", accountId, e);
            throw new ResourceNotFoundException("Failed to fetch liked list");
        }
    }

    @Override
    public String getEncryptedShare(String verifyType, String accountId) {
        AccountEntity account = findOneByAccountId(accountId, AccountEntity.class);
        if ("PINCODE".equalsIgnoreCase(verifyType)){
            return account.getEncryptedPinCode();
        } else if ("PASSWORD".equalsIgnoreCase(verifyType)) {
            return account.getShareEncryptedByPassword();
        }
        return "Something wrong";
    }

    @Override
    public Map<String, Object> ratedList(String accountId) {
        LOGGER.info("Fetching rated list for account with ID: {}", accountId);
        try {
            AccountEntity account = accountRepository.findOneByAccountId(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

            List<String> ratedList = account.getRateList();
            List<Rating> ratings = contentGrpcClientService.getRatingsByRatingIds(ratedList);
            List<Map<String, String>> result = ratings.stream()
                    .map(rating -> {
                        Map<String, String> map = new HashMap<>();
                        map.put("novelId", rating.getNovelId());
                        map.put("ratingId", rating.getRatingId());
                        map.put("rating", String.valueOf(rating.getRating()));
                        return map;
                    })
                    .collect(Collectors.toList());
            Map<String, Object> response = new HashMap<>();
            response.put("ratedList", result);
            return response;
        } catch (Exception e) {
            LOGGER.error("Error fetching rated list for account with ID: {}", accountId, e);
            throw new ResourceNotFoundException("Failed to fetch rated list");
        }
    }

    /*
     * this function will upload image to s3 and return the url that can access
     */
    // @Override
    // public String uploadImage(MultipartFile file) {
    // LOGGER.info("Uploading image to S3");
    // try {
    // String originalFilename = file.getOriginalFilename();
    // String extension =
    // originalFilename.substring(originalFilename.lastIndexOf(".") + 1);

    // String fileKey = "image/" + UUID.randomUUID() + "." + extension;

    // s3Service.uploadFile(fileKey, file.getInputStream(), file.getContentType());

    // return s3Service.getPublicUrl(fileKey);
    // } catch (Exception e) {
    // LOGGER.error("Error uploading image to S3", e);
    // throw new RuntimeException("Failed to upload image to S3", e);
    // }
    // }
}