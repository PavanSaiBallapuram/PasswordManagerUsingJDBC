package com.passwordmanager;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Utility class for encrypting and decrypting passwords
 * Uses AES encryption
 */
public class PasswordEncryption {
    private static final String ALGORITHM = "AES";
    
    // Master key - In production, this should be stored securely (e.g., environment variable, key file)
    // For this example, we'll use a default key. Users should change this!
    private static final String MASTER_KEY = "MySecretKey12345"; // 16 characters for AES-128
    
    /**
     * Encrypt a password
     * @param password Plain text password
     * @return Encrypted password (Base64 encoded)
     */
    public static String encrypt(String password) {
        try {
            // Ensure key is exactly 16 bytes for AES-128
            byte[] keyBytes = MASTER_KEY.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length != 16) {
                // Pad or truncate to 16 bytes
                byte[] paddedKey = new byte[16];
                System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 16));
                keyBytes = paddedKey;
            }
            
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            
            byte[] encryptedBytes = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error encrypting password", e);
        }
    }
    
    /**
     * Decrypt a password
     * @param encryptedPassword Encrypted password (Base64 encoded)
     * @return Plain text password
     */
    public static String decrypt(String encryptedPassword) {
        try {
            // Ensure key is exactly 16 bytes for AES-128
            byte[] keyBytes = MASTER_KEY.getBytes(StandardCharsets.UTF_8);
            if (keyBytes.length != 16) {
                // Pad or truncate to 16 bytes
                byte[] paddedKey = new byte[16];
                System.arraycopy(keyBytes, 0, paddedKey, 0, Math.min(keyBytes.length, 16));
                keyBytes = paddedKey;
            }
            
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            
            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedPassword));
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Error decrypting password", e);
        }
    }
}

