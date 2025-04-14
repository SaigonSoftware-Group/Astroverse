package com.blockchain.blockchain_service.services;

import java.math.BigInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.gas.DefaultGasProvider;

import io.micrometer.common.util.StringUtils;

@Service
public class BlockchainService {

    private final Web3j web3j;
    private final Credentials credentials;
    private final String contractAddress;
    private AstroContent contract;

    @Autowired
    public BlockchainService(
            Web3j web3j,
            Credentials credentials,
            @Value("${blockchain.ethereum.contract.address:}") String contractAddress) {
        this.web3j = web3j;
        this.credentials = credentials;
        this.contractAddress = contractAddress;

        if (StringUtils.isNotEmpty(contractAddress)) {
            this.contract = AstroContent.load(
                    contractAddress, web3j, credentials,
                    new DefaultGasProvider());
        }
    }

    public String recordPurchase(String purchaseId, String contentId, BigInteger weiAmount) {
        try {
            TransactionReceipt receipt = contract.recordPurchase(
                    purchaseId, contentId).send();

            return receipt.getTransactionHash();
        } catch (Exception e) {
            throw new RuntimeException("Failed to record purchase on blockchain", e);
        }
    }

    public boolean verifyOwnership(String address, String contentId) {
        try {
            return contract.verifyOwnership(address, contentId).send();
        } catch (Exception e) {
            throw new RuntimeException("Failed to verify ownership", e);
        }
    }
}
