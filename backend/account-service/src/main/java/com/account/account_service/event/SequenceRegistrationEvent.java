package com.account.account_service.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.account.account_service.grpc.client.SequenceGeneratorClient;
import com.account.account_service.models.AccountEntity;
import com.account.account_service.models.dependence.BasicInfoEntity;
import com.account.account_service.repositories.AccountRepository;
import com.account.account_service.enums.AccountStatus;
import com.account.account_service.enums.AccountLevel;
import com.account.account_service.enums.PaymentStatus;
import com.account.account_service.utils.HashUtil;
import com.astro.shared.grpc.SequenceGeneratorServiceGrpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import javax.annotation.PostConstruct;
import java.util.ArrayList;

@Component
public class SequenceRegistrationEvent {
    private static final Logger LOGGER = LoggerFactory.getLogger(SequenceRegistrationEvent.class);
    
    @Value("${grpc.server.host:config-server}")
    private String grpcServerHost;
    
    @Value("${grpc.server.port:6565}")
    private int grpcServerPort;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @PostConstruct
    public void registerSequences() {
        LOGGER.info("Starting sequence registration on application startup");
        
        // Connect to gRPC server
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(grpcServerHost, grpcServerPort)
                .usePlaintext()
                .build();
        
        try {
            SequenceGeneratorServiceGrpc.SequenceGeneratorServiceBlockingStub stub = 
                SequenceGeneratorServiceGrpc.newBlockingStub(channel);
            
            // Register account service sequences
            LOGGER.info("Registering account service sequences");
            SequenceGeneratorClient.registerSequence(stub, "account", "ACC", 7);
            SequenceGeneratorClient.registerSequence(stub, "role", "ROL", 4);
            
        } catch (Exception e) {
            LOGGER.error("Failed to register sequences", e);
        } finally {
            channel.shutdown();
        }
        
        // Create system account for Premium payments
        createSystemAccountIfNotExists();
    }
    
    private void createSystemAccountIfNotExists() {
        try {
            final String SYSTEM_ACCOUNT_ID = "ACC0000000";
            
            // Check if system account already exists
            if (accountRepository.existsByAccountId(SYSTEM_ACCOUNT_ID)) {
                LOGGER.info("System account {} already exists", SYSTEM_ACCOUNT_ID);
                return;
            }
            
            LOGGER.info("Creating system account {} for Premium payments", SYSTEM_ACCOUNT_ID);
            
            // Create system account
            AccountEntity systemAccount = AccountEntity.builder()
                    .accountId(SYSTEM_ACCOUNT_ID)
                    .username("system_astroverse")
                    .email("system@astroverse.com")
                    .alias("Astroverse System")
                    .password(HashUtil.hashPassword("SystemAccount@2024"))
                    .basicInfo(BasicInfoEntity.builder().build())
                    .balance(0L)
                    .status(AccountStatus.ACTIVE)
                    .level(AccountLevel.VENUS)
                    .paymentStatus(PaymentStatus.ACTIVE)
                    .isPremium(false)
                    .roleIdList(new ArrayList<>())
                    .favList(new ArrayList<>())
                    .rateList(new ArrayList<>())
                    .build();
            
            accountRepository.save(systemAccount);
            LOGGER.info("✅ Successfully created system account {}", SYSTEM_ACCOUNT_ID);
            
        } catch (Exception e) {
            LOGGER.error("❌ Failed to create system account", e);
        }
    }
}