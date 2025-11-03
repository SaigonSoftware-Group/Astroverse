package com.transaction.transaction_service.service;

import com.transaction.transaction_service.controllers.VNPayController;
import com.transaction.transaction_service.controllers.ZaloPayController;
import com.transaction.transaction_service.dtos.requests.TransactionRequestDTO;
import com.transaction.transaction_service.dtos.responses.TransactionResponseDTO;
import com.transaction.transaction_service.dtos.responses.VnPayResponseDTO;
import com.transaction.transaction_service.dtos.responses.ZaloPayResponseDTO;
import com.transaction.transaction_service.enums.TransactionType;
import com.transaction.transaction_service.enums.VerifyType;
import com.transaction.transaction_service.events.TransactionStatusEvent;
import com.transaction.transaction_service.exceptions.TransactionException;
import com.transaction.transaction_service.models.transaction.Transaction;
import com.transaction.transaction_service.repositories.TransactionRepository;

import com.transaction.transaction_service.responses.ApiResponse;
import com.transaction.transaction_service.utils.BlockchainUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.xml.bind.DatatypeConverter;
import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.ServletWebRequest;

@Transactional
@Service
@RequiredArgsConstructor
public class TransactionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository transactionRepository;

    private final Integer RATIO = 100;

    @Autowired
    private VNPayController vnPayController;

    @Autowired
    private ZaloPayController zaloPayController;

    @Autowired
    private AccountGrpcService accountGrpcService;

    @Autowired
    private ContentGrpcService contentGrpcService;

    @Autowired
    private BlockchainForwardService blockchainForwardService;

    @Autowired
    private SequenceGeneratorService sequenceGeneratorService;

    public TransactionResponseDTO createTransaction(TransactionRequestDTO request, String transId) {
        Transaction transaction = Transaction.builder()
                .userId(request.getUserId())
                .amount(request.getAmount())
                .transactionId(transId)
                .accountWalletAddress(request.getAccountWalletAddress())
                .status("PENDING")
                .paymentMethod(request.getPaymentMethod())
                .createAt(LocalDateTime.now())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        return new TransactionResponseDTO(savedTransaction.getUserId(), savedTransaction.getStatus(),
                savedTransaction.getTransactionId());
    }

    @EventListener
    public void handleTransactionEvent(TransactionStatusEvent event) {

        System.out.println("Updated Status!!!!");

        String transactionId = event.getTransactionId();
        String status = event.getStatus();
        // VerifyType verifyType = event.getVerifyType();
        // String code = event.getCode();
        // String accountId = event.getAccountId();

        LOGGER.info("Transaction status updated: {} - {}", transactionId, status);
        this.updateTransaction(transactionId, status);
    }

    public boolean isAccountExist(String accountId) {
        try {
            Long balance = accountGrpcService.getAccountBalance(accountId);
            boolean exists = balance != null && balance.intValue() >= 0;
            LOGGER.info("Account {} exists: {}, balance: {}", accountId, exists, balance);
            return exists;
        } catch (Exception e) {
            LOGGER.error("Error checking account existence for {}: {}", accountId, e.getMessage());
            return false;
        }
    }

    public ResponseEntity<ApiResponse<TransactionResponseDTO>> processVnPayPayment(
            TransactionRequestDTO requestDTO, ServletWebRequest webRequest) {
        if (!isAccountExist(requestDTO.getUserId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.badRequest("Account does not exist", webRequest.getRequest().getRequestURI()));
        }

        String transId = sequenceGeneratorService.generateSequence("transaction");

        // create record into database
        TransactionResponseDTO transactionResponseDTO = this.createTransaction(requestDTO, transId);
        LOGGER.info("Transaction created with id: {}", transactionResponseDTO.getTransactionId());
        // Call VNPAY API via VNPayController
        HttpServletRequest req = webRequest.getRequest();
        VnPayResponseDTO vnPayResponse = vnPayController.createPaymentTransaction(transId, requestDTO, req);

        if (vnPayResponse != null && "SUCCESS".equals(vnPayResponse.getStatus())) {

            transactionResponseDTO.setUrl(vnPayResponse.getUrl());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created("Transaction created successfully", transactionResponseDTO,
                            webRequest.getRequest().getRequestURI()));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("VNPAY payment failed", webRequest.getRequest().getRequestURI()));
        }
    }

    public ResponseEntity<ApiResponse<TransactionResponseDTO>> processZaloPayPayment(
            TransactionRequestDTO requestDTO, ServletWebRequest webRequest) {
        if (!isAccountExist(requestDTO.getUserId())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.badRequest("Account does not exist", webRequest.getRequest().getRequestURI()));
        }

        String transId = sequenceGeneratorService.generateSequence("transaction");
        // create record into database
        TransactionResponseDTO transactionResponseDTO = this.createTransaction(requestDTO, transId);

        // Call ZALOPAY API via ZaloPayController
        HttpServletRequest req = webRequest.getRequest();
        ZaloPayResponseDTO zaloPayResponse = zaloPayController.createPaymentTransaction(transId, requestDTO);

        if (zaloPayResponse != null && "SUCCESS".equals(zaloPayResponse.getStatus())) {

            transactionResponseDTO.setUrl(zaloPayResponse.getUrl());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created("Transaction created successfully", transactionResponseDTO,
                            webRequest.getRequest().getRequestURI()));

        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("ZALOPAY payment failed", webRequest.getRequest().getRequestURI()));
        }
    }

    public Transaction getTransactionById(String id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionException("Transaction not found with id: " + id));
    }

    public Transaction getTransactionByTransId(String id) {
        return transactionRepository.findByTransactionId(id);
    }

    public Page<Transaction> getTransactionByUser(String userId, Pageable pageable) {
        return transactionRepository.findByUserId(userId, pageable);
    }

    public Page<Transaction> getAllTransaction(Pageable pageable) {
        Page<Transaction> transactionPage = transactionRepository.findAll(pageable);
        return transactionPage;
    }


    public Page<Transaction> searchTrans(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new ValidationException("Search keyword cannot be empty");
        }

        LOGGER.info("Searching novels with keyword: {}", keyword);
        Page<Transaction> transactionPage = transactionRepository
                .findByTransactionIdContainingOrUserIdContaining(keyword, keyword, pageable);
        return transactionPage;
    }

    public List<Transaction> getTransactionsByStatus(String status) {
        return transactionRepository.findByStatus(status);
    }

    public Transaction updateTransaction(String transId, String status) {
        Transaction transaction = getTransactionByTransId(transId);
        transaction.setStatus(status);

        if ("SUCCESS".equalsIgnoreCase(status)) {
            accountGrpcService.deposit(transaction.getUserId(), (long) (transaction.getAmount() / RATIO));
            CompletableFuture.runAsync(() -> {
                blockchainForwardService.deposit(transaction.getAccountWalletAddress(),
                        String.valueOf(transaction.getAmount() / RATIO), transId);
            });
        }
        return transactionRepository.save(transaction);
    }

    @Transactional
    public void deleteTransaction(String id) {
        Transaction transaction = getTransactionById(id);
        transactionRepository.delete(transaction);
    }

    public boolean transferTransaction(String fromAccountId, String fromAccountWalletAddress, String toAccountId,
            String toAccountWalletAddress, Long amount, String productId, VerifyType verifyType, String verifyString) {
        String transId = sequenceGeneratorService.generateSequence("transaction");
        
        LOGGER.info("🔄 Processing transfer transaction: {} → {}, amount: {}, product: {}", 
            fromAccountId, toAccountId, amount, productId);
        
        try {
            Long fromAccountBalance = accountGrpcService.getAccountBalance(fromAccountId);
            Long toAccountBalance = accountGrpcService.getAccountBalance(toAccountId);
            boolean isProductExist = contentGrpcService.isProductExist(productId);

            if (!isProductExist) {
                throw new TransactionException("Product does not exist: " + productId);
            }

            // Validate from account
            if (fromAccountBalance == null || fromAccountBalance < 0) {
                throw new TransactionException("From account does not exist or invalid: " + fromAccountId);
            }
            
            if (fromAccountBalance < amount) {
                throw new TransactionException("Insufficient balance for account: " + fromAccountId + 
                    " (required: " + amount + ", available: " + fromAccountBalance + ")");
            }

            // For system account (toAccountId), we allow negative balance or non-existence
            // This is normal for system accounts that receive payments
            if (toAccountBalance == null || toAccountBalance < 0) {
                LOGGER.warn("⚠️ To account {} might not exist or has negative balance, but proceeding with transfer", toAccountId);
            }
            
        } catch (Exception e) {
            LOGGER.error("❌ Error during balance validation: {}", e.getMessage());
            throw new TransactionException("Failed to validate account balances: " + e.getMessage());
        }
        try {

            boolean transferStatus = accountGrpcService.transfer(fromAccountId, toAccountId, amount, productId);

            if (!transferStatus) {
                // throw new TransactionException("Transfer failed");
                return false;
            }

            Transaction transaction = Transaction.builder()
                    .transactionId(transId)
                    .userId(fromAccountId)
                    .accountWalletAddress(fromAccountWalletAddress)
                    .toAccountId(toAccountId)
                    .toAccountWalletAddress(toAccountWalletAddress)
                    .amount(Integer.parseInt(amount.toString()))
                    .status("SUCCESS")
                    .paymentMethod("METEOR")
                    .transactionType(TransactionType.TRANSFER)
                    .createAt(LocalDateTime.now())
                    .build();

            String encryptedShare = accountGrpcService.getEncryptedShare(verifyType, fromAccountId);
            String share = BlockchainUtil.decryptShare(encryptedShare, verifyString);

            CompletableFuture.runAsync(() -> {
                try {
                    blockchainForwardService.transfer(fromAccountWalletAddress, toAccountWalletAddress,
                            String.valueOf(amount), share, transId);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            transactionRepository.save(transaction);
            return true;

        } catch (Exception e) {
            // throw new TransactionException("Transfer failed: " + e.getMessage());
            return false;
        }
    }

    public boolean withdrawTransaction(String accountId, String accountWalletAddress, Long amount,
            VerifyType verifyType, String verifyString) {
        String transId = sequenceGeneratorService.generateSequence("transaction");
        Long accountBalance = accountGrpcService.getAccountBalance(accountId);

        if (accountBalance < amount) {
            throw new TransactionException("Insufficient balance for account: " + accountId);
        }
        try {
            // boolean withdrawStatus = accountGrpcService.withdraw(accountId, amount);

            // if (!withdrawStatus) {
            // // throw new TransactionException("Withdraw failed");
            // return false;
            // }

            Transaction transaction = Transaction.builder()
                    .transactionId(transId)
                    .userId(accountId)
                    .accountWalletAddress(accountWalletAddress)
                    .amount(Integer.parseInt(amount.toString()))
                    .status("PENDING")
                    .paymentMethod("METEOR")
                    .transactionType(TransactionType.WITHDRAW)
                    .createAt(LocalDateTime.now())
                    .build();
            String encryptedShare = accountGrpcService.getEncryptedShare(verifyType, accountId);
            String share = BlockchainUtil.decryptShare(encryptedShare, verifyString);

            CompletableFuture.runAsync(() -> {
                try {
                    blockchainForwardService.withdraw(accountWalletAddress, String.valueOf(amount), share, transId);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            transactionRepository.save(transaction);
            return true;

        } catch (Exception e) {

            throw new TransactionException("Withdraw failed: " + e.getMessage());
            // return false;
        }
    }

    // in an advanced mechanism, should implement using digital bill for
    // verification, also record the admin who make the approval
    public boolean processWithdraw(String transactionId, boolean accepted) {
        try {
            Transaction transaction = getTransactionByTransId(transactionId);
            if(accepted) {
                transaction.setStatus("SUCCESS");
                CompletableFuture.runAsync(() -> {
                    try {
                        accountGrpcService.withdraw(transaction.getUserId(), (long) transaction.getAmount());
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            } else {
                transaction.setStatus("DECLINED");
                CompletableFuture.runAsync(() -> {
                    try {
                        blockchainForwardService.deposit(transaction.getAccountWalletAddress(), String.valueOf(transaction.getAmount()), transactionId);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            transactionRepository.save(transaction);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}