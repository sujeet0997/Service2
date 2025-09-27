package in.cdac.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.security.Security;
import java.util.Base64;

import javax.crypto.SecretKey;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

public class DecryptResponseFromInput {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final String rsaPrivateKeyBase64 = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAmaURQioJjUQVII8uhAVFWg/YpxSaLH6UTdUfaw2SQk1ITvaeDfcoURnkdgY6A/EfowyHAvYYbdh3RYap+u83Vv4c8Aiw6lYroW0BPWZv+CKmTli4sNu9Tta+h9wQuC7HalsA8QzW+mx/aRAE3xoGI7bzVgHiKteSb/ET/lQChHFyINPIJ/Rkvty5uCuJGZS121m6wT7p8qyJwtfxfLZ6NGzaCCwwymyTKW9+d3eQPYQl/v5Akd91b0Qo1QrdLR8n/agCPGm+8OTuqOL2HGhqgO4p1K1aI5NzUg3/fkJy93BRFyKxVmHiAmbU2iscVpf+8ffCL0aGxw89bFfumTntIwIDAQAB";
    private static final String hmacSecretKey = "your-super-secret-hmac-key-12345";

    static {
        // Add Bouncy Castle provider
        Security.addProvider(new BouncyCastleProvider());
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Enter JSON response (end with empty line):");

        // Read JSON from console (Java 1.8 compatible)
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) break; // Java 1.8 compatible
            sb.append(line);
        }

        String jsonInput = sb.toString();
        if (jsonInput.isEmpty()) {
            System.out.println("No input received. Exiting...");
            return;
        }

        // Parse JSON
        JsonNode root = objectMapper.readTree(jsonInput);
        JsonNode msgNode = root.path("msg");
        JsonNode msgHeader = msgNode.path("header");

        String encryptedSessionKey = msgHeader.path("requestSessionKey").asText();
        String encryptedData = msgNode.path("data").asText();
        String ivBase64 = msgHeader.path("iv").asText();

        // 1. Clean Base64 strings
        encryptedSessionKey = cleanBase64(encryptedSessionKey);
        encryptedData = cleanBase64(encryptedData);

        // 2. Decrypt AES session key using RSA (Bouncy Castle)
        SecretKey aesKey = RSAUtil.decryptSessionKey(encryptedSessionKey, rsaPrivateKeyBase64);
        System.out.println("AES Session Key: " + Base64.getEncoder().encodeToString(aesKey.getEncoded()));

        // 3. Decode IV
        byte[] iv = Base64.getDecoder().decode(ivBase64);

        // 4. Decrypt AES-GCM payload (Bouncy Castle)
        String decryptedPayload = AESGCMUtil.decrypt(encryptedData, aesKey, iv);
        System.out.println("\nDecrypted Payload JSON: " + decryptedPayload);

        // 5. Convert payload JSON array to key-value pairs
        JsonNode payloadArray = objectMapper.readTree(decryptedPayload);
        System.out.println("\nPayload Key-Value Pairs:");
        if (payloadArray.isArray()) {
            for (JsonNode item : payloadArray) {
                item.fields().forEachRemaining(entry -> {
                    System.out.println(entry.getKey() + " : " + entry.getValue().asText());
                });
            }
        }
    }

    private static String cleanBase64(String base64) {
        if (base64 == null) return "";
        return base64.replaceAll("\\s+", "");
    }
}
