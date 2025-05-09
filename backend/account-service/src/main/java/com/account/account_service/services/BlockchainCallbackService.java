package com.account.account_service.services;

import com.account.account_service.enums.PaymentStatus;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.utils.BlockchainUtil;

import jakarta.xml.bind.DatatypeConverter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class BlockchainCallbackService {
    private static final Logger LOGGER = LoggerFactory.getLogger(BlockchainCallbackService.class);

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private EmailService emailService;

    public void updateAccountState(String username, String walletAddress, List<String> shares, String password,
            boolean allowPayment, boolean sendWelcomeMail, boolean oauth) throws Exception {

        String tmpPassword = oauth ? password : null;
        LOGGER.info("Temporary password: {}", tmpPassword);

        String recoveryCode = BlockchainUtil.generateResetCode(8);

        AccountEntity account = accountService.findOneByUsername(username, AccountEntity.class);
        // Create a new account with oauth will generate a new password and send it to
        // the user
        if (sendWelcomeMail)
            account.setPinCodeEnable(false);

            CompletableFuture.runAsync(() -> {
                try {
                    emailService.sendWelcomeEmailWithRecoveryCode(
                            account.getEmail(),
                            account.getUsername(),
                            recoveryCode,
                            tmpPassword);
                } catch (Exception e) {
                    LOGGER.error("Failed to send welcome email: " + e.getMessage());
                }
            });

        if (allowPayment)
            account.setPaymentStatus(PaymentStatus.ACTIVE);
        account.setWalletAddress(walletAddress);

        LOGGER.info("Updating account state for user: {} with shares: {}, {}, {}", username, shares.getFirst(),
                shares.get(1), shares.getLast());

        byte[] share1Bytes = DatatypeConverter.parseHexBinary(shares.getFirst());
        String encryptedShare1 = BlockchainUtil.encryptShare(share1Bytes, recoveryCode);

        byte[] share2Bytes = DatatypeConverter.parseHexBinary(shares.get(1));
        String encryptedShare2 = BlockchainUtil.encryptShare(share2Bytes, password);

        byte[] share3Bytes = DatatypeConverter.parseHexBinary(shares.getLast());
        String encryptedShare3 = BlockchainUtil.encryptShare(share3Bytes, password);

        account.setEncryptedRecoveryCode(encryptedShare1);

        account.setEncryptedPinCode(encryptedShare2);

        account.setShareEncryptedByPassword(encryptedShare3);

        accountRepository.save(account);
        LOGGER.info("Account state updated for user: {}", username);
    }
}
