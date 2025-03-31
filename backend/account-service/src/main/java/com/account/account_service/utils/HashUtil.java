package com.account.account_service.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class HashUtil {

    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 10000;
    private static final String SEPARATOR = ":";

    public static String hashPassword(String password) {
        try {
            // Generate random salt
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);

            // Hash password with salt
            byte[] hashedBytes = hashWithSalt(password, salt, ITERATIONS);

            // Encode salt and hash for storage
            String saltStr = Base64.getEncoder().encodeToString(salt);
            String hashedStr = Base64.getEncoder().encodeToString(hashedBytes);

            // Return combined string: iterations:salt:hash
            return ITERATIONS + SEPARATOR + saltStr + SEPARATOR + hashedStr;
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public static boolean verifyPassword(String password, String storedHash) {
        try {
            // Split stored value to get iterations, salt and hash
            String[] parts = storedHash.split(SEPARATOR);
            if (parts.length != 3) {
                return false;
            }

            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] originalHash = Base64.getDecoder().decode(parts[2]);

            // Hash input password with same salt and iterations
            byte[] testHash = hashWithSalt(password, salt, iterations);

            // Compare hashes using constant-time comparison
            return MessageDigest.isEqual(originalHash, testHash);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] hashWithSalt(String password, byte[] salt, int iterations) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        md.update(salt);

        byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));

        // Perform multiple iterations
        for (int i = 0; i < iterations - 1; i++) {
            md.reset();
            hash = md.digest(hash);
        }

        return hash;
    }

    public static String generateRandomPassword() {
        // Define character pools
        String upperCaseLetters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowerCaseLetters = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        String specialCharacters = "!@#$%^&*()-_=+[]{}|;:,.<>?";

        // Create a StringBuilder with minimum length
        StringBuilder password = new StringBuilder();

        // Ensure at least one character from each required category
        password.append(upperCaseLetters.charAt((int) (Math.random() * upperCaseLetters.length())));
        password.append(lowerCaseLetters.charAt((int) (Math.random() * lowerCaseLetters.length())));
        password.append(numbers.charAt((int) (Math.random() * numbers.length())));
        password.append(specialCharacters.charAt((int) (Math.random() * specialCharacters.length())));

        // Combined all character sets for the remaining length
        String allChars = upperCaseLetters + lowerCaseLetters + numbers + specialCharacters;

        // Fill the rest of the password to reach at least 8 characters
        while (password.length() < 8) {
            password.append(allChars.charAt((int) (Math.random() * allChars.length())));
        }

        // Shuffle the password (Fisher-Yates algorithm)
        char[] passwordArray = password.toString().toCharArray();
        for (int i = passwordArray.length - 1; i > 0; i--) {
            int index = (int) (Math.random() * (i + 1));
            // Simple swap
            char temp = passwordArray[index];
            passwordArray[index] = passwordArray[i];
            passwordArray[i] = temp;
        }

        return new String(passwordArray);
    }
}