package in.cdac.util;

import java.time.Instant;
import java.util.Base64;

import javax.crypto.SecretKey;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Utility to generate a secure encrypted request JSON.
 * Uses AES-GCM + RSA-OAEP + HMAC (all via Bouncy Castle).
 */
public class RequestGenerator {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // Use actual keys from your properties
    private static final String rsaPublicKeyBase64 = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAmaURQioJjUQVII8uhAVFWg/YpxSaLH6UTdUfaw2SQk1ITvaeDfcoURnkdgY6A/EfowyHAvYYbdh3RYap+u83Vv4c8Aiw6lYroW0BPWZv+CKmTli4sNu9Tta+h9wQuC7HalsA8QzW+mx/aRAE3xoGI7bzVgHiKteSb/ET/lQChHFyINPIJ/Rkvty5uCuJGZS121m6wT7p8qyJwtfxfLZ6NGzaCCwwymyTKW9+d3eQPYQl/v5Akd91b0Qo1QrdLR8n/agCPGm+8OTuqOL2HGhqgO4p1K1aI5NzUg3/fkJy93BRFyKxVmHiAmbU2iscVpf+8ffCL0aGxw89bFfumTntIwIDAQAB";
    private static final String hmacSecretKey = "your-super-secret-hmac-key-12345";

    public static void main(String[] args) throws Exception {
        String encryptedRequest = generateEncryptedRequest();
        System.out.println("Generated Encrypted Request:");
        System.out.println(encryptedRequest);
    }

    public static String generateEncryptedRequest() throws Exception {
        // 1. Build payload array
        ArrayNode payloadArray = createPayloadArray();
        String payload = objectMapper.writeValueAsString(payloadArray);
        System.out.println("Original Payload: " + payload);

        int totalCount = payloadArray.size();

        // 2. Generate AES key and IV
        SecretKey aesKey = AESGCMUtil.generateKey();
        byte[] iv = AESGCMUtil.generateIV();

        // 3. Encrypt the payload
        String encryptedData = AESGCMUtil.encrypt(payload, aesKey, iv);

        // 4. Encrypt session key with RSA
        String encryptedSessionKey = RSAUtil.encryptSessionKey(aesKey, rsaPublicKeyBase64);

        // 5. Generate HMAC over header JSON + encrypted data
        ObjectNode header = createHeader(totalCount);
        String headerJson = objectMapper.writeValueAsString(header);
        String hmac = HMACUtil.generateHMAC(headerJson + encryptedData, hmacSecretKey);

        // 6. Build final request JSON
        ObjectNode request = objectMapper.createObjectNode();

        // Header
        request.set("header", header);

        // Msg Header
        ObjectNode msgHeader = objectMapper.createObjectNode();
        msgHeader.put("alg", "AES-256-GCM");
        msgHeader.put("enc", "RSA-OAEP");
        msgHeader.put("requestSessionKey", encryptedSessionKey);
        msgHeader.put("thumbprint", "thumbprint_string");
        msgHeader.put("iv", Base64.getEncoder().encodeToString(iv));

        // Msg
        ObjectNode msg = objectMapper.createObjectNode();
        msg.set("header", msgHeader);
        msg.put("data", encryptedData);
        msg.put("requestHMAC", hmac);

        // Complete request
        request.put("signature", hmac);
        request.set("msg", msg);

        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request);
    }

    private static ObjectNode createHeader(int totalCount) {
        ObjectNode header = objectMapper.createObjectNode();
        header.put("ver", "1.0.0");
        header.put("msgId", "TEST123");
        header.put("msgTs", Instant.now().toString());
        header.put("action", "search");
        header.put("tid", "registered");
        header.put("ac", "AUA123");
        header.put("sa", "SubAUA001");
        header.put("lk", "LICENSEKEY123");
        header.put("totalCount", totalCount);
        header.put("isMsgEncrypted", true);
        return header;
    }

    // Example payload
    private static ArrayNode createPayloadArray() {
        ArrayNode payloadArray = objectMapper.createArrayNode();

        ObjectNode item1 = objectMapper.createObjectNode();
        item1.put("type", "uid");
        item1.put("uidToken", "123456789012");
        payloadArray.add(item1);

        ObjectNode item2 = objectMapper.createObjectNode();
        item2.put("type", "uid");
        item2.put("uidToken", "987654321098");
        payloadArray.add(item2);

        ObjectNode item3 = objectMapper.createObjectNode();
        item3.put("type", "token");
        item3.put("uidToken", "abcdef123456");
        payloadArray.add(item3);

        return payloadArray;
    }
}
