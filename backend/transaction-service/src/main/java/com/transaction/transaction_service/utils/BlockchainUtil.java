package com.transaction.transaction_service.utils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import jakarta.xml.bind.DatatypeConverter;

import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class BlockchainUtil {

    private static final int AES_KEY_SIZE = 16; // 128 bits
    private static final int PBKDF2_ITERATIONS = 100_000;
    private static final int KEY_LENGTH = 128;

    public static byte[] generateAESKey() {
        return getRandomBytes(AES_KEY_SIZE);
    }

    public static Map<String, byte[]> encryptPrivateKey(byte[] privateKey, byte[] aesKey) throws Exception {
        byte[] iv = getRandomBytes(AES_KEY_SIZE);
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesKey, "AES"), new IvParameterSpec(iv));
        byte[] ciphertext = cipher.doFinal(privateKey);
        Map<String, byte[]> result = new HashMap<>();
        result.put("iv", iv);
        result.put("ciphertext", ciphertext);
        return result;
    }

    public static byte[][] splitKey(byte[] aesKey) {
        return new byte[][] { aesKey, aesKey };
    }

    public static String generateResetCode(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public static String decryptShare(String encryptedShareData, String code) throws Exception {
        // Parse the base64 encoded string
        String[] parts = encryptedShareData.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid encrypted share data format");
        }
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] iv = Base64.getDecoder().decode(parts[1]);
        byte[] encryptedShare = Base64.getDecoder().decode(parts[2]);

        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(code.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH);
        SecretKey tmp = factory.generateSecret(spec);
        SecretKeySpec derivedKey = new SecretKeySpec(tmp.getEncoded(), "AES");

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, derivedKey, new IvParameterSpec(iv));
        byte[] paddedPlaintext = cipher.doFinal(encryptedShare);
        byte[] plaintext = unpad(paddedPlaintext); // Remove padding

        // Return as hex string instead of Base64
        return DatatypeConverter.printHexBinary(plaintext).toLowerCase();
    }

    public static String encryptShare(byte[] share, String code) throws Exception {
        byte[] salt = getRandomBytes(16);
        byte[] iv = getRandomBytes(16);

        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(code.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH);
        SecretKey tmp = factory.generateSecret(spec);
        SecretKeySpec derivedKey = new SecretKeySpec(tmp.getEncoded(), "AES");

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, derivedKey, new IvParameterSpec(iv));
        byte[] padded = pad(share);
        byte[] encryptedShare = cipher.doFinal(padded);

        String saltString = Base64.getEncoder().encodeToString(salt);
        String ivString = Base64.getEncoder().encodeToString(iv);
        String encryptedString = Base64.getEncoder().encodeToString(encryptedShare);
        return saltString + "." + ivString + "." + encryptedString;
    }

    public static byte[] recoverAESKey(String code, byte[] salt, byte[] iv, byte[] encryptedShare) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(code.toCharArray(), salt, PBKDF2_ITERATIONS, 128);
        SecretKey tmp = factory.generateSecret(spec);
        SecretKeySpec derivedKey = new SecretKeySpec(tmp.getEncoded(), "AES");

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, derivedKey, new IvParameterSpec(iv));
        byte[] decrypted = cipher.doFinal(encryptedShare);
        return unpad(decrypted);
    }

    public static byte[] decryptPrivateKey(byte[] ciphertext, byte[] aesKey, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(aesKey, "AES"), new IvParameterSpec(iv));
        return cipher.doFinal(ciphertext);
    }

    // Helper: generate random bytes
    public static byte[] getRandomBytes(int length) {
        byte[] bytes = new byte[length];
        new SecureRandom().nextBytes(bytes);
        return bytes;
    }

    // Helper: pad for safety (if needed)
    private static byte[] pad(byte[] data) {
        int padding = AES_KEY_SIZE - (data.length % AES_KEY_SIZE);
        byte[] result = Arrays.copyOf(data, data.length + padding);
        Arrays.fill(result, data.length, result.length, (byte) padding);
        return result;
    }

    // Helper: unpad after decryption
    private static byte[] unpad(byte[] padded) {
        int pad = padded[padded.length - 1];
        return Arrays.copyOf(padded, padded.length - pad);
    }
}
