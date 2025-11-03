package com.account.account_service.services.impl;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import com.account.account_service.dtos.response.RegainShareResDTO;
import com.account.account_service.services.*;
import com.account.account_service.utils.BlockchainUtil;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.account.account_service.dtos.OAuthUserInfo;
import com.account.account_service.dtos.request.AccountCreateReqDTO;
import com.account.account_service.dtos.request.AccountLoginReqDTO;
import com.account.account_service.dtos.request.AccountLogoutReqDTO;
import com.account.account_service.dtos.request.AccountResetReqDTO;
import com.account.account_service.dtos.request.RefreshATReqDTO;
import com.account.account_service.dtos.response.AccountCreateResDTO;
import com.account.account_service.dtos.response.AccountLoginResDTO;
import com.account.account_service.enums.AccountStatus;
import com.account.account_service.exceptions.business.AuthenticationException;
import com.account.account_service.exceptions.business.DuplicateResourceException;
import com.account.account_service.exceptions.business.ExpiredOTPException;
import com.account.account_service.exceptions.business.MalformedActionException;
import com.account.account_service.exceptions.business.ResourceNotFoundException;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.models.VerificationTokenEntity;
import com.account.account_service.models.dependence.BasicInfoEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.repositories.TokenRepository;
import com.account.account_service.repositories.RoleRepository;
import com.account.account_service.utils.HashUtil;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private SequenceGeneratorService sequenceGeneratorService;

    @Autowired
    private JwtGeneratorService jwtGeneratorService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private GoogleService googleService;

    @Autowired
    private BlockchainForwardService blockchainForwardService;

    @Autowired
    private BlockchainCallbackService blockchainCallbackService;

    @Autowired
    AccountService accountService;

    @Autowired
    private ModelMapper modelMapper;

    private static final long OTP_EXPIRATION = 10 * 60 * 1000; // 2 minutes

    @Override
    public AccountCreateResDTO save(AccountCreateReqDTO accountDTO) {
        LOGGER.info("Creating new account with username: " + accountDTO.getUsername());
        AccountEntity accountEntity = accountDTO.toAccountEntity();
        accountEntity.setAccountId(sequenceGeneratorService.generateSequence("account"));

        if (accountRepository.existsByUsername(accountEntity.getUsername())
                || accountRepository.existsByEmail(accountEntity.getEmail())) {
            throw new DuplicateResourceException(AccountEntity.class, "username or email", accountDTO.toString());
        }

        final long NOW = System.currentTimeMillis();
        final String verificationToken = UUID.randomUUID().toString().replace("-", "");
        /*
         * Send email to verify email
         * and wait for user to verify
         * then return if verified
         * else down
         */
        // Send verification email asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                emailService.sendVerificationEmail(
                        accountEntity.getEmail(),
                        accountEntity.getUsername(),
                        verificationToken);
            } catch (Exception e) {
                LOGGER.error("Failed to send verification email: " + e.getMessage());
            }
        });

        try {
            String encryptedPassword = BlockchainUtil.encryptShare(accountDTO.getPassword().getBytes(),
                    verificationToken);
            tokenRepository.save(
                    new VerificationTokenEntity(verificationToken, accountEntity.getAccountId(),
                            encryptedPassword, NOW + OTP_EXPIRATION));
        } catch (Exception e) {
            LOGGER.error("Failed to encrypt password: " + e.getMessage());
            throw new RuntimeException("Failed to encrypt password");
        }

        // tokenRepository.save(
        // new VerificationTokenEntity(verificationToken, accountEntity.getAccountId(),
        // NOW + OTP_EXPIRATION));

        // CompletableFuture.runAsync(() -> {
        // try {
        // blockchainForwardService.createUser(accountEntity.getUsername(),
        // accountEntity.getEmail(),
        // accountDTO.getPassword(), false);
        // } catch (Exception e) {
        // LOGGER.error("Failed to make wallet: " + e.getMessage());
        // }
        // });

        AccountEntity savedAccount = accountRepository.save(accountEntity);
        return new AccountCreateResDTO(savedAccount);
    }

    @Override
    public boolean verifyAccount(String token) {
        VerificationTokenEntity tokenEntity = tokenRepository.findOneByVerificationToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid OTP"));

        AccountEntity account = accountService.findOneByAccountId(tokenEntity.getAccountId(), AccountEntity.class);

        if (new Date(tokenEntity.getExpiredAt()).before(new Date())) {
            // remove OTP from db
            tokenRepository.delete(tokenEntity);
            accountRepository.deleteByAccountId(tokenEntity.getAccountId());
            throw new ExpiredOTPException();
        }

        if (!tokenEntity.getVerificationToken().equals(token)) {
            throw new ResourceNotFoundException("Invalid OTP");
        }

        CompletableFuture.runAsync(() -> {
            try {
                String decryptedPassword = BlockchainUtil.decryptShare(tokenEntity.getPassword(),
                        tokenEntity.getVerificationToken());
                blockchainForwardService.createUser(account.getUsername(),
                        account.getEmail(),
                        decryptedPassword,
                        false);
            } catch (Exception e) {
                LOGGER.error("Failed to make wallet: " + e.getMessage());
            }
        });

        // remove OTP from db
        tokenRepository.delete(tokenEntity);
        accountRepository.setStatusByAccountId(tokenEntity.getAccountId(), AccountStatus.ACTIVE);

        return true;
    }

    @Override
    public <T> T login(AccountLoginReqDTO accountDTO, Class<T> responseType) {
        String username = accountDTO.getUsername();
        String password = accountDTO.getPassword();

        AccountEntity account = accountRepository.findOneByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with username: " + username));

        if (!HashUtil.verifyPassword(password, account.getPassword())) {
            throw new ResourceNotFoundException("Invalid password for username: " + username);
        }

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AuthenticationException("Account is not active");
        }
        // Generate tokens
        List<String> roleIds = account.getRoleIdList();
        List<String> roleNameList = new ArrayList<String>();
        for (String roleId : roleIds) {
            roleNameList.add(roleRepository.getRoleNameByRoleId(roleId));
        }

        AccountLoginResDTO accountLoginResDTO = jwtGeneratorService.generateTokens(account.getAccountId(),
                roleNameList);

        // add Refresh Token to db
        accountRepository.addRefreshToken(account.getAccountId(), accountLoginResDTO.getRefreshToken());

        return modelMapper.map(accountLoginResDTO, responseType);
    }

    @Override
    public <T> T refreshAccessToken(RefreshATReqDTO req, Class<T> responseType) {
        AccountEntity account = accountRepository.findOneByAccountId(req.getAccountId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Account not found with accountId: " + req.getAccountId()));

        // validate refresh token in db
        List<String> refreshTokenList = account.getRefreshTokenList();
        if (refreshTokenList.isEmpty() || !refreshTokenList.contains(req.getRefreshToken())) {
            throw new ResourceNotFoundException("Invalid refresh token");
        }

        // get Account RoleIds
        List<String> roleIds = account.getRoleIdList();
        List<String> roleNameList = new ArrayList<String>();
        for (String roleId : roleIds) {
            roleNameList.add(roleRepository.getRoleNameByRoleId(roleId));
        }

        AccountLoginResDTO accountLoginResDTO = jwtGeneratorService.regainTokens(req.getRefreshToken(), roleNameList);

        // ! update Refresh Token in db (can improved in the future) -> because in
        // ! gateway have to create rpc call to account to know which RT is not expired
        // ! and in blocklist

        /*
         * There must be a cron or something that run periodically to remove old
         * RT in db that is expired and in blocklist
         */

        accountRepository.removeRefreshToken(account.getAccountId(), req.getRefreshToken());
        accountRepository.addOldRefreshToken(account.getAccountId(), req.getRefreshToken());

        return modelMapper.map(accountLoginResDTO, responseType);
    }

    @Override
    public boolean logout(AccountLogoutReqDTO req) {
        AccountEntity account = accountRepository.findOneByAccountId(req.getAccountId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Account not found with accountId: " + req.getAccountId()));

        accountRepository.removeRefreshToken(account.getAccountId(), req.getRefreshToken());
        accountRepository.addOldRefreshToken(account.getAccountId(), req.getRefreshToken());

        //
        return true;
    }

    @Override
    public boolean logoutAll(String accountId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'logoutAll'");
    }

    @Override
    public boolean resetPassword(String token, AccountResetReqDTO reqDTO) {
        try {
            VerificationTokenEntity tokenEntity = tokenRepository.findOneByVerificationToken(token)
                    .orElseThrow(() -> new ResourceNotFoundException("Invalid OTP"));

            if (new Date(tokenEntity.getExpiredAt()).before(new Date())) {
                // remove OTP from db
                tokenRepository.delete(tokenEntity);
                accountRepository.deleteByAccountId(tokenEntity.getAccountId());
                throw new ExpiredOTPException();
            }

            if (!tokenEntity.getVerificationToken().equals(token)) {
                throw new ResourceNotFoundException("Invalid OTP");
            }

            // if (!tokenEntity.getAccountId().equals(reqDTO.getAccountId())) {
            // throw new MalformedActionException();
            // }

            AccountEntity account = accountRepository.findOneByAccountId(tokenEntity.getAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Account not found with accountId: " + tokenEntity.getAccountId()));

            // validate new password ensure it is not the same as old password in last 3
            // months
            // also check new pwd with the current pwd have to be different
            /*
             * will be implemented in the future
             */

            // remove OTP from db
            tokenRepository.delete(tokenEntity);

            accountRepository.addOldPassword(account.getAccountId(), account.getPassword());

            accountRepository.updatePasswordByAccountId(account.getAccountId(),
                    HashUtil.hashPassword(reqDTO.getNewPassword()));

            String share = BlockchainUtil.decryptShare(account.getEncryptedRecoveryCode(), reqDTO.getRecoveryCode());

            Map<String, Object> response = blockchainForwardService.regainShare(account.getWalletAddress(), share);
            RegainShareResDTO convertedResponse = modelMapper.map(response, RegainShareResDTO.class);
            blockchainCallbackService.updateAccountState(convertedResponse.getUsername(),
                    convertedResponse.getAddress(),
                    convertedResponse.getShares(), reqDTO.getNewPassword(), false, true, false);

            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public boolean sendResetPasswordEmail(String email) {
        LOGGER.info("Sending reset password email to " + email);

        AccountEntity account = accountRepository.findOneByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with email: " + email));

        final long NOW = System.currentTimeMillis();
        final String verificationToken = UUID.randomUUID().toString().replace("-", "");
        // tokenRepository.save(
        //         new VerificationTokenEntity(verificationToken, account.getAccountId(), NOW + OTP_EXPIRATION));
        tokenRepository.save(VerificationTokenEntity.builder()
                .verificationToken(verificationToken)
                .accountId(account.getAccountId())
                .expiredAt(NOW + OTP_EXPIRATION)
                .build());

        try {
            emailService.sendPasswordResetEmail(email, email, verificationToken);
        } catch (Exception e) {
            LOGGER.error("Failed to send verification email: " + e.getMessage());
            return false;
        }
        LOGGER.info("Sent reset password email to " + email);

        return true;
    }

    @Override
    public <T> T loginOAuth(String authorizationCode, Class<T> responseType) {
        LOGGER.info("Processing OAuth login with authorization code");

        try {
            // 1. Exchange authorization code for OAuth provider tokens
            OAuthUserInfo userInfo = googleService.exchangeCodeForUserInfo(authorizationCode);

            LOGGER.info("OAuth user info: {}", userInfo.toString());

            // 2. Find existing user or create new one
            AccountEntity account = accountRepository.findOneByEmail(userInfo.getEmail())
                    .orElseGet(() -> createOAuthAccount(userInfo));

            // 3. Handle account status
            if (account.getStatus() != AccountStatus.ACTIVE) {
                // Activate account if it was pending (OAuth accounts are pre-verified)
                accountRepository.setStatusByAccountId(account.getAccountId(), AccountStatus.ACTIVE);
                account.setStatus(AccountStatus.ACTIVE);
            }

            // 4. Generate application tokens
            List<String> roleNameList = new ArrayList<>();
            for (String roleId : account.getRoleIdList()) {
                roleNameList.add(roleRepository.getRoleNameByRoleId(roleId));
            }

            AccountLoginResDTO loginResponse = jwtGeneratorService.generateTokens(
                    account.getAccountId(), roleNameList);

            // 5. Store refresh token in database
            accountRepository.addRefreshToken(account.getAccountId(), loginResponse.getRefreshToken());

            // 6. Return response with tokens
            return modelMapper.map(loginResponse, responseType);
        } catch (Exception e) {
            LOGGER.error("OAuth login failed: " + e.getMessage(), e);
            throw new AuthenticationException("OAuth authentication failed: " + e.getMessage());
        }
    }

    /**
     * Creates a new account for an OAuth user
     */
    private AccountEntity createOAuthAccount(OAuthUserInfo userInfo) {
        LOGGER.info("Creating new OAuth account for: {}", userInfo.getEmail());

        // Generate a username based on email or name
        String username = userInfo.getEmail().split("@")[0];
        if (accountRepository.existsByUsername(username)) {
            username = username + "_" + UUID.randomUUID().toString().substring(0, 5);
        }

        AccountEntity account = new AccountEntity();
        account.setAccountId(sequenceGeneratorService.generateSequence("account"));
        account.setEmail(userInfo.getEmail());
        account.setUsername(username);
        account.setAlias(userInfo.getName() != null ? userInfo.getName() : username);

        // Generate random secure password
        String randomPassword = HashUtil.generateRandomPassword();
        account.setPassword(HashUtil.hashPassword(randomPassword));

        // Set default role (USER)
        List<String> defaultRoles = new ArrayList<>();
        defaultRoles.add("ROL0002"); // Assuming ROL0002 is USER role
        account.setRoleIdList(defaultRoles);

        // OAuth accounts are pre-verified
        account.setStatus(AccountStatus.ACTIVE);

        // Save basic profile info if available
        if (userInfo.getPictureUrl() != null || userInfo.getLocale() != null) {
            BasicInfoEntity basicInfo = new BasicInfoEntity();
            if (userInfo.getPictureUrl() != null) {
                basicInfo.setAvatarPath(userInfo.getPictureUrl());
            }
            account.setBasicInfo(basicInfo);
        }

        CompletableFuture.runAsync(() -> {
            try {
                blockchainForwardService.createUser(account.getUsername(), account.getEmail(),
                        randomPassword, true);
            } catch (Exception e) {
                LOGGER.error("Failed to make wallet: " + e.getMessage());
            }
        });

        return accountRepository.save(account);
    }

}
