package com.blockchain.blockchain_service.models;

public record WalletDetails(
        String address,
        String privateKey,
        String publicKey,
        String walletFilePath) {
}