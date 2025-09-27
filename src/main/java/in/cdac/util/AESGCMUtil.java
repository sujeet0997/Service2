package in.cdac.util;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.Security;

/**
 * Utility for AES-GCM encryption/decryption using Bouncy Castle.
 */
public class AESGCMUtil {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    private static final int GCM_TAG_LENGTH = 128;   // Authentication tag length (bits)
    private static final int GCM_IV_LENGTH = 12;    // Recommended 12-byte IV
    private static final int AES_KEY_SIZE = 256;    // 256-bit AES

    /**
     * Generate a random AES-256 key.
     */
    public static SecretKey generateKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES", "BC");
            keyGen.init(AES_KEY_SIZE);
            return keyGen.generateKey();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate AES key", e);
        }
    }

    /**
     * Generate a random IV of recommended length (12 bytes).
     */
    public static byte[] generateIV() {
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    /**
     * Encrypt plaintext using AES-GCM.
     */
    public static String encrypt(String plaintext, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding", "BC");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
        return Base64.toBase64String(ciphertext);
    }

    /**
     * Decrypt ciphertext using AES-GCM.
     */
    public static String decrypt(String encryptedData, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding", "BC");
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        byte[] decryptedBytes = cipher.doFinal(Base64.decode(encryptedData));
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    /**
     * Build SecretKey from raw bytes.
     */
    public static SecretKey fromBytes(byte[] keyBytes) {
        return new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Encode SecretKey to Base64.
     */
    public static String keyToBase64(SecretKey key) {
        return Base64.toBase64String(key.getEncoded());
    }

    /**
     * Decode Base64 string into SecretKey.
     */
    public static SecretKey keyFromBase64(String base64Key) {
        return new SecretKeySpec(Base64.decode(base64Key), "AES");
    }

    /**
     * Generate a fixed test key for local/debug use.
     */
    public static SecretKey generateTestKey() {
        String testKeyBase64 = "K34VFiiu0qar9xWICc9PPCt+FRYortKmq/cViAnPTzw="; // 256-bit Base64
        byte[] keyBytes = java.util.Base64.getDecoder().decode(testKeyBase64);
        return new SecretKeySpec(keyBytes, "AES");
    }
}
