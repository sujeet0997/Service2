package in.cdac.Generator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Security;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;

public class Pollrequestgenerator {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final String RSA_PUBLIC_KEY_BASE64 = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAmaURQioJjUQVII8uhAVFWg/YpxSaLH6UTdUfaw2SQk1ITvaeDfcoURnkdgY6A/EfowyHAvYYbdh3RYap+u83Vv4c8Aiw6lYroW0BPWZv+CKmTli4sNu9Tta+h9wQuC7HalsA8QzW+mx/aRAE3xoGI7bzVgHiKteSb/ET/lQChHFyINPIJ/Rkvty5uCuJGZS121m6wT7p8qyJwtfxfLZ6NGzaCCwwymyTKW9+d3eQPYQl/v5Akd91b0Qo1QrdLR8n/agCPGm+8OTuqOL2HGhqgO4p1K1aI5NzUg3/fkJy93BRFyKxVmHiAmbU2iscVpf+8ffCL0aGxw89bFfumTntIwIDAQAB";
    private static final String HMAC_SECRET = "your-super-secret-hmac-key-12345";

    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());

        // 1. Prepare datafield
        ObjectNode dataField = objectMapper.createObjectNode();
        dataField.put("ac", "AUA_CODE_001");
        dataField.put("sa", "SUB_AUA_CODE_001");
        dataField.put("lastPolledDate", Instant.now().toString());
        String dataFieldJson = objectMapper.writeValueAsString(dataField);

        // 2. Generate AES-256 key
        KeyGenerator keyGen = KeyGenerator.getInstance("AES", "BC");
        keyGen.init(256);
        SecretKey aesKey = keyGen.generateKey();

        // 3. Generate IV
        byte[] iv = new byte[12];
        java.security.SecureRandom.getInstanceStrong().nextBytes(iv);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv);

        // 4. Encrypt data using AES-GCM
        Cipher aesCipher = Cipher.getInstance("AES/GCM/NoPadding", "BC");
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec);
        byte[] encryptedData = aesCipher.doFinal(dataFieldJson.getBytes(StandardCharsets.UTF_8));
        String encryptedDataB64 = Base64.toBase64String(encryptedData);

        // 5. Encrypt AES key using RSA-OAEP
        byte[] pubKeyBytes = Base64.decode(RSA_PUBLIC_KEY_BASE64);
        PublicKey rsaPublicKey = KeyFactory.getInstance("RSA", "BC").generatePublic(new X509EncodedKeySpec(pubKeyBytes));

        Cipher rsaCipher = Cipher.getInstance("RSA/None/OAEPWithSHA256AndMGF1Padding", "BC");
        rsaCipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);
        byte[] encryptedKeyBytes = rsaCipher.doFinal(aesKey.getEncoded());
        String encryptedSessionKeyB64 = Base64.toBase64String(encryptedKeyBytes);

        // 6. Build JSON
        ObjectNode header = objectMapper.createObjectNode();
        header.put("ver", "1.0");
        header.put("msgId", "MSG123456");
        header.put("msgTs", Instant.now().toString());
        header.put("lk", "ASA_LICENSE_KEY_001");
        header.put("ac", "AUA_CODE_001");
        header.put("sa", "SUB_AUA_CODE_001");
        header.put("action", "notify");
        header.put("isMessageEncrypted", true);

        ObjectNode msgHeader = objectMapper.createObjectNode();
        msgHeader.put("alg", "AES-256-GCM");
        msgHeader.put("enc", "RSA-OAEP");
        msgHeader.put("requestSessionKey", encryptedSessionKeyB64);
        msgHeader.put("thumbprint", "THUMBPRINT_STRING");
        msgHeader.put("iv", Base64.toBase64String(iv));

        ObjectNode msg = objectMapper.createObjectNode();
        msg.put("txnId", "TXN1234567890");
        msg.set("header", msgHeader);
        msg.put("data", encryptedDataB64);

        // 7. HMAC of msg block
        Mac mac = Mac.getInstance("HmacSHA256", "BC");
        mac.init(new SecretKeySpec(HMAC_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hmacBytes = mac.doFinal(objectMapper.writeValueAsBytes(msg));
        msg.put("requestHMAC", Base64.toBase64String(hmacBytes));

        // 8. Signature of {header}+{msg}
        byte[] signatureBytes = mac.doFinal((objectMapper.writeValueAsString(header) + objectMapper.writeValueAsString(msg)).getBytes(StandardCharsets.UTF_8));
        String signatureB64 = Base64.toBase64String(signatureBytes);

        ObjectNode request = objectMapper.createObjectNode();
        request.put("signature", signatureB64);
        request.set("header", header);
        request.set("msg", msg);

        System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request));
    }
}
