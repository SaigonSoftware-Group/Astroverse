package com.blockchain.blockchain_service.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

@Configuration
public class BlockchainConfig {

    @Value("${blockchain.ethereum.network:http://localhost:8545}")
    private String networkUrl;

    @Value("${blockchain.ethereum.contract.address:}")
    private String contractAddress;

    @Bean
    public Web3j web3j() {
        return Web3j.build(new HttpService(networkUrl));
    }

    @Bean
    public Credentials credentials(@Value("${blockchain.ethereum.wallet.private-key:}") String privateKey) {
        // For development only - in production use a secure way to handle private keys
        return Credentials.create(privateKey);
    }
}
