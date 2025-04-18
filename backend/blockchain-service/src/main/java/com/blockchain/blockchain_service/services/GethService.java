package com.blockchain.blockchain_service.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.crypto.*;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.admin.Admin;
import org.web3j.protocol.admin.methods.response.PersonalUnlockAccount;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.*;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.utils.Convert;
import org.web3j.utils.Numeric;

import com.blockchain.blockchain_service.models.WalletDetails;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Paths;
import java.util.Optional;

/*
 * This service is responsible for interacting with the Geth client.
 * It provides methods to send transactions, query the blockchain,
 * and perform other blockchain-related operations.
 * It uses the Web3j library to communicate with the Geth client.
 * It also handles the connection to the Ethereum client,
 * including IPC and HTTP connections.
 * The service is configured to use the Geth client,
 * and it can be extended to support other Ethereum clients in the future. 
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GethService {
    
    private final Web3j web3j;
    private final Admin admin;
    
    @Value("${ethereum.wallet.directory:./wallets}")
    private String walletDirectory;
    
    @Value("${ethereum.contract.address:}")
    private String contractAddress;
    
    @Value("${ethereum.network.chainId:1337}")
    private long chainId;

    /**
     * Get the blockchain client version
     * @return Client version as string
     * @throws IOException If there's an error communicating with the client
     */
    public String getClientVersion() throws IOException {
        Web3ClientVersion web3ClientVersion = web3j.web3ClientVersion().send();
        if (web3ClientVersion.hasError()) {
            throw new IOException("Error getting client version: " + web3ClientVersion.getError().getMessage());
        }
        return web3ClientVersion.getWeb3ClientVersion();
    }
    
    /**
     * Get the current block number
     * @return Current block number
     * @throws IOException If there's an error communicating with the client
     */
    public BigInteger getBlockNumber() throws IOException {
        EthBlockNumber ethBlockNumber = web3j.ethBlockNumber().send();
        if (ethBlockNumber.hasError()) {
            throw new IOException("Error getting block number: " + ethBlockNumber.getError().getMessage());
        }
        return ethBlockNumber.getBlockNumber();
    }

    /**
     * Get balance of an Ethereum address
     * @param address Ethereum address to query
     * @return Balance in wei as BigInteger
     * @throws IOException If there's an error communicating with the client
     */
    public BigInteger getBalance(String address) throws IOException {
        EthGetBalance ethGetBalance = web3j
                .ethGetBalance(address, DefaultBlockParameterName.LATEST)
                .send();
        
        if (ethGetBalance.hasError()) {
            throw new IOException("Error getting balance: " + ethGetBalance.getError().getMessage());
        }
        return ethGetBalance.getBalance();
    }
    
    /**
     * Get balance of an Ethereum address in Ether
     * @param address Ethereum address to query
     * @return Balance in Ether as BigDecimal
     * @throws IOException If there's an error communicating with the client
     */
    public BigDecimal getBalanceInEther(String address) throws IOException {
        BigInteger weiBalance = getBalance(address);
        return Convert.fromWei(new BigDecimal(weiBalance), Convert.Unit.ETHER);
    }

    /**
     * Create a new Ethereum wallet
     * @param password Password to encrypt the wallet
     * @return Wallet credentials including address
     * @throws Exception If there's an error creating the wallet
     */
    public WalletDetails createWallet(String password) throws Exception {
        // Ensure wallet directory exists
        File walletDir = new File(walletDirectory);
        if (!walletDir.exists()) {
            if (!walletDir.mkdirs()) {
                throw new IOException("Failed to create wallet directory: " + walletDirectory);
            }
        }
        
        // Create credentials and wallet file
        ECKeyPair keyPair = Keys.createEcKeyPair();
        WalletFile walletFile = Wallet.createStandard(password, keyPair);
        
        // Generate unique filename
        String address = walletFile.getAddress();
        String filename = WalletUtils.generateWalletFile(password, keyPair, walletDir, true);
        
        log.info("Created new wallet with address: 0x{} at {}", address, filename);
        
        return new WalletDetails(
                "0x" + address,
                keyPair.getPrivateKey().toString(16),
                keyPair.getPublicKey().toString(16),
                Paths.get(walletDirectory, filename).toString()
        );
    }
    
    /**
     * Load wallet credentials from file
     * @param walletFile Path to the wallet file
     * @param password Password to decrypt the wallet
     * @return Credentials object
     * @throws IOException If there's an error reading or decrypting the wallet
     * @throws CipherException If the password is incorrect
     */
    public Credentials loadCredentials(String walletFile, String password) throws IOException, CipherException {
        return WalletUtils.loadCredentials(password, walletFile);
    }
    
    /**
     * Load wallet credentials from private key
     * @param privateKey Private key in hex format (with or without 0x prefix)
     * @return Credentials object
     */
    public Credentials loadCredentialsFromPrivateKey(String privateKey) {
        privateKey = Numeric.cleanHexPrefix(privateKey);
        BigInteger privateKeyBi = new BigInteger(privateKey, 16);
        return Credentials.create(privateKeyBi.toString(16));
    }

    /**
     * Send Ether from one address to another
     * @param fromPrivateKey Private key of the sending address
     * @param toAddress Recipient address
     * @param etherValue Amount to send in Ether
     * @return Transaction hash
     * @throws Exception If the transaction fails
     */
    public String sendEther(String fromPrivateKey, String toAddress, BigDecimal etherValue) throws Exception {
        Credentials credentials = loadCredentialsFromPrivateKey(fromPrivateKey);
        String fromAddress = credentials.getAddress();
        
        BigInteger valueInWei = Convert.toWei(etherValue, Convert.Unit.ETHER).toBigIntegerExact();
        BigInteger nonce = getNonce(fromAddress);
        
        // Get gas price and limit
        BigInteger gasPrice = getGasPrice();
        BigInteger gasLimit = BigInteger.valueOf(21000); // Standard gas limit for ETH transfer
        
        // Create transaction
        RawTransaction rawTransaction = RawTransaction.createEtherTransaction(
                nonce, gasPrice, gasLimit, toAddress, valueInWei);
        
        // Sign and send transaction
        byte[] signedMessage = TransactionEncoder.signMessage(rawTransaction, chainId, credentials);
        String hexValue = Numeric.toHexString(signedMessage);
        
        EthSendTransaction ethSendTransaction = web3j.ethSendRawTransaction(hexValue).send();
        
        if (ethSendTransaction.hasError()) {
            throw new RuntimeException("Transaction error: " + ethSendTransaction.getError().getMessage());
        }
        
        String transactionHash = ethSendTransaction.getTransactionHash();
        log.info("Sent {} ETH from {} to {}, tx hash: {}", 
                etherValue, fromAddress, toAddress, transactionHash);
        
        return transactionHash;
    }
    
    /**
     * Get current gas price from the network
     * @return Gas price in wei
     * @throws IOException If there's an error communicating with the client
     */
    public BigInteger getGasPrice() throws IOException {
        EthGasPrice ethGasPrice = web3j.ethGasPrice().send();
        if (ethGasPrice.hasError()) {
            throw new IOException("Error getting gas price: " + ethGasPrice.getError().getMessage());
        }
        return ethGasPrice.getGasPrice();
    }
    
    /**
     * Get transaction nonce for an address
     * @param address Ethereum address
     * @return Next nonce to use for transactions
     * @throws IOException If there's an error communicating with the client
     */
    public BigInteger getNonce(String address) throws IOException {
        EthGetTransactionCount ethGetTransactionCount = web3j
                .ethGetTransactionCount(address, DefaultBlockParameterName.PENDING)
                .send();
        
        if (ethGetTransactionCount.hasError()) {
            throw new IOException("Error getting nonce: " + ethGetTransactionCount.getError().getMessage());
        }
        
        return ethGetTransactionCount.getTransactionCount();
    }
    
    /**
     * Check transaction receipt and status
     * @param transactionHash Transaction hash to check
     * @return Transaction receipt with status
     * @throws IOException If there's an error communicating with the client
     * @throws InterruptedException If waiting for transaction is interrupted
     */
    public TransactionReceipt getTransactionReceipt(String transactionHash) 
            throws IOException, InterruptedException {
        
        // Initial check
        Optional<TransactionReceipt> receiptOptional = getTransactionReceiptNow(transactionHash);
        if (receiptOptional.isPresent()) {
            return receiptOptional.get();
        }
        
        // Wait for confirmation (poll every 2 seconds, max 5 minutes)
        int attempts = 0;
        while (attempts < 150) {
            Thread.sleep(2000);
            receiptOptional = getTransactionReceiptNow(transactionHash);
            if (receiptOptional.isPresent()) {
                return receiptOptional.get();
            }
            attempts++;
        }
        
        throw new RuntimeException("Transaction receipt not found after waiting: " + transactionHash);
    }
    
    private Optional<TransactionReceipt> getTransactionReceiptNow(String transactionHash) throws IOException {
        EthGetTransactionReceipt ethGetTransactionReceipt = web3j
                .ethGetTransactionReceipt(transactionHash)
                .send();
        
        if (ethGetTransactionReceipt.hasError()) {
            throw new IOException("Error getting receipt: " + ethGetTransactionReceipt.getError().getMessage());
        }
        
        return ethGetTransactionReceipt.getTransactionReceipt();
    }
    
    /**
     * Unlock account in the Ethereum client (if managing accounts in the Ethereum client)
     * @param address Address to unlock
     * @param password Password for the account
     * @param durationSeconds Duration to keep the account unlocked (in seconds)
     * @return True if account was successfully unlocked
     * @throws IOException If there's an error communicating with the client
     */
    public boolean unlockAccount(String address, String password, long durationSeconds) throws IOException {
        PersonalUnlockAccount personalUnlockAccount = admin
                .personalUnlockAccount(address, password, BigInteger.valueOf(durationSeconds))
                .send();
        
        if (personalUnlockAccount.hasError()) {
            log.error("Error unlocking account: {}", personalUnlockAccount.getError().getMessage());
            return false;
        }
        
        return personalUnlockAccount.accountUnlocked();
    }
    
    /**
     * Create transaction manager for smart contract interactions
     * @param credentials User credentials
     * @return Transaction manager
     */
    public TransactionManager createTransactionManager(Credentials credentials) {
        return new RawTransactionManager(web3j, credentials, chainId);
    }
    
    /**
     * Get default gas provider for contract interactions
     * @return Gas provider
     */
    public ContractGasProvider getDefaultGasProvider() {
        return new DefaultGasProvider();
    }
    
    /**
     * Get transaction details
     * @param txHash Transaction hash
     * @return Transaction details
     * @throws IOException If there's an error communicating with the client
     */
    public org.web3j.protocol.core.methods.response.Transaction getTransaction(String txHash) throws IOException {
        EthTransaction ethTransaction = web3j.ethGetTransactionByHash(txHash).send();
        if (ethTransaction.hasError()) {
            throw new IOException("Error getting transaction: " + ethTransaction.getError().getMessage());
        }
        return ethTransaction.getTransaction().orElse(null);
    }
    
    /**
     * Check if transaction was successful
     * @param transactionHash Transaction hash
     * @return True if transaction was successful
     * @throws IOException If there's an error communicating with the client
     * @throws InterruptedException If waiting for transaction is interrupted
     */
    public boolean isTransactionSuccessful(String transactionHash) 
            throws IOException, InterruptedException {
        TransactionReceipt receipt = getTransactionReceipt(transactionHash);
        return receipt.isStatusOK();
    }
    
    /**
     * Data class to return wallet details
     */

}