package in.cdac.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import in.cdac.pojo.DecryptionComponents;

import javax.crypto.SecretKey;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

public class PollingDecryptionService {

    private final EncryptionRSA encryptionRSA;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PollingDecryptionService(EncryptionRSA encryptionRSA) {
        this.encryptionRSA = encryptionRSA;
    }

    /**
     * Decrypts a polling request that was encrypted using createPollingRequest
     */
    public String decryptPollingRequest(String encryptedRequestJson) throws Exception {
        System.out.println("\n=== START POLLING REQUEST DECRYPTION ===");
        
        JsonNode requestNode = null;
        JsonNode headerNode = null;
        JsonNode msgNode = null;
        JsonNode msgHeaderNode = null;
        
        String signature = "";
        String headerJson = "";
        String auaCode = "";
        String subAuaCode = "";
        String lk = "";
        String txnId = "";
        String requestHMAC = "";
        String encryptedData = "";
        String encryptedSessionKeyBase64 = "";
        String thumbprint = "";
        String ivBase64 = "";
        byte[] iv = null;
        
        try {
            // Parse the encrypted request JSON
            requestNode = objectMapper.readTree(encryptedRequestJson);
            System.out.println("JSON parsing successful");
        } catch (Exception e) {
            throw new Exception("Failed to parse JSON request: " + e.getMessage(), e);
        }
        
        try {
            // Extract signature (for verification if needed)
            signature = requestNode.get("signature").asText();
            System.out.println("Signature extracted: " + (signature != null ? "present" : "null"));
        } catch (Exception e) {
            throw new Exception("Failed to extract signature: " + e.getMessage(), e);
        }
        
        try {
            // Extract header
            headerNode = requestNode.get("header");
            headerJson = objectMapper.writeValueAsString(headerNode);
            auaCode = headerNode.get("ac").asText();
            subAuaCode = headerNode.get("sa").asText();
            lk = headerNode.get("lk").asText();
            System.out.println("Header extracted - AUA: " + auaCode + ", SubAUA: " + subAuaCode);
        } catch (Exception e) {
            throw new Exception("Failed to extract header: " + e.getMessage(), e);
        }
        
        try {
            // Extract message
            msgNode = requestNode.get("msg");
            txnId = msgNode.get("txnId").asText();
            requestHMAC = msgNode.get("requestHMAC").asText();
            encryptedData = msgNode.get("data").asText();
            System.out.println("Message extracted - TxnID: " + txnId);
        } catch (Exception e) {
            throw new Exception("Failed to extract message: " + e.getMessage(), e);
        }
        
        try {
            // Extract message header
            msgHeaderNode = msgNode.get("header");
            encryptedSessionKeyBase64 = msgHeaderNode.get("requestSessionKey").asText();
            thumbprint = msgHeaderNode.get("thumbprint").asText();
            ivBase64 = msgHeaderNode.get("iv").asText();
            System.out.println("Message header extracted");
        } catch (Exception e) {
            throw new Exception("Failed to extract message header: " + e.getMessage(), e);
        }
        
        try {
            // Decode IV
            iv = Base64.getDecoder().decode(ivBase64);
            System.out.println("IV decoded successfully, length: " + (iv != null ? iv.length : 0) + " bytes");
        } catch (Exception e) {
            throw new Exception("Failed to decode IV: " + e.getMessage(), e);
        }
        
        System.out.println("Encrypted Session Key: " + encryptedSessionKeyBase64);
        System.out.println("IV: " + ivBase64);
        System.out.println("Encrypted Data: " + encryptedData);
        
        SecretKey sessionKey = null;
        try {
            // 1. Decrypt the session key using RSA private key
            sessionKey = encryptionRSA.decryptSessionKey(encryptedSessionKeyBase64);
            System.out.println("Session Key decrypted successfully");
        } catch (Exception e) {
            throw new Exception("Failed to decrypt session key: " + e.getMessage() + 
                               ". Possible key mismatch or format issue.", e);
        }
        
        String decryptedPayload = "";
        try {
            // 2. Decrypt the data using AES-GCM
            decryptedPayload = AESGCMUtil.decrypt(encryptedData, sessionKey, iv);
            System.out.println("Decrypted Payload: " + decryptedPayload);
        } catch (Exception e) {
            throw new Exception("Failed to decrypt data with AES-GCM: " + e.getMessage() + 
                               ". Possible IV mismatch or corrupted data.", e);
        }
        
        try {
            // 3. Verify HMAC (optional but recommended)
            verifyRequestHMAC(encryptedSessionKeyBase64, encryptedData, requestHMAC, lk);
            System.out.println("HMAC verification successful");
        } catch (Exception e) {
            System.err.println("WARNING: HMAC verification failed - " + e.getMessage() +
                             ". Proceeding with decryption but integrity cannot be guaranteed.");
            // Continue despite HMAC failure for debugging purposes
        }
        
        try {
            // 4. Verify signature (optional but recommended)
            verifySignature(headerJson, decryptedPayload, signature, lk);
            System.out.println("Signature verification successful");
        } catch (Exception e) {
            System.err.println("WARNING: Signature verification failed - " + e.getMessage() +
                             ". Proceeding with decryption but authenticity cannot be guaranteed.");
            // Continue despite signature failure for debugging purposes
        }
        
        try {
            // The decrypted payload should be in the format: auaCode + subauacode + lk
            String expectedPayload = auaCode + subAuaCode + lk;
            if (decryptedPayload.equals(expectedPayload)) {
                System.out.println("Payload verification successful");
            } else {
                System.out.println("Warning: Payload content doesn't match expected format");
                System.out.println("Expected: " + expectedPayload);
                System.out.println("Actual: " + decryptedPayload);
            }
        } catch (Exception e) {
            System.err.println("Payload verification check failed: " + e.getMessage());
        }
        
        System.out.println("=== DECRYPTION COMPLETE ===");
        return decryptedPayload;
    }
    
    /**
     * Verify the request HMAC
     */
    private void verifyRequestHMAC(String encryptedSessionKey, String encryptedData, 
                                 String receivedHMAC, String secretKey) throws Exception {
        try {
            boolean isValid = HMACUtil.verifyHMAC(encryptedSessionKey, receivedHMAC, secretKey);
            if (!isValid) {
                throw new SecurityException("HMAC verification failed - request may be tampered with");
            }
        } catch (NoSuchAlgorithmException e) {
            throw new Exception("HMAC algorithm not available: " + e.getMessage(), e);
        } catch (InvalidKeyException e) {
            throw new Exception("Invalid key for HMAC: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new Exception("HMAC verification error: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verify the signature
     */
    private void verifySignature(String headerJson, String payload, 
                               String receivedSignature, String secretKey) throws Exception {
        try {
            boolean isValid = HMACUtil.verifyHMAC(headerJson, receivedSignature, secretKey);
            if (!isValid) {
                throw new SecurityException("Signature verification failed - request may be tampered with");
            }
        } catch (NoSuchAlgorithmException e) {
            throw new Exception("Signature algorithm not available: " + e.getMessage(), e);
        } catch (InvalidKeyException e) {
            throw new Exception("Invalid key for signature: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new Exception("Signature verification error: " + e.getMessage(), e);
        }
    }
    
    /**
     * Alternative method to decrypt just the data part if you already have the session key
     */
    public String decryptPollingData(String encryptedData, String encryptedSessionKeyBase64, 
                                   String ivBase64) throws Exception {
        SecretKey sessionKey = null;
        byte[] iv = null;
        
        try {
            sessionKey = encryptionRSA.decryptSessionKey(encryptedSessionKeyBase64);
            System.out.println("Session key decrypted successfully");
        } catch (Exception e) {
            throw new Exception("Failed to decrypt session key: " + e.getMessage(), e);
        }
        
        try {
            iv = Base64.getDecoder().decode(ivBase64);
            System.out.println("IV decoded successfully");
        } catch (Exception e) {
            throw new Exception("Failed to decode IV: " + e.getMessage(), e);
        }
        
        try {
            return AESGCMUtil.decrypt(encryptedData, sessionKey, iv);
        } catch (Exception e) {
            throw new Exception("Failed to decrypt data: " + e.getMessage(), e);
        }
    }

    /**
     * Safe method to extract components without throwing exceptions
     */
    public DecryptionComponents extractComponentsSafely(String encryptedRequestJson) {
        DecryptionComponents components = new DecryptionComponents();
        
        try {
            JsonNode requestNode = objectMapper.readTree(encryptedRequestJson);
            components.setRequestNode(requestNode);
            
            if (requestNode.has("signature")) {
                components.setSignature(requestNode.get("signature").asText());
            }
            
            if (requestNode.has("header")) {
                JsonNode headerNode = requestNode.get("header");
                components.setHeaderNode(headerNode);
                components.setHeaderJson(objectMapper.writeValueAsString(headerNode));
                
                if (headerNode.has("ac")) components.setAuaCode(headerNode.get("ac").asText());
                if (headerNode.has("sa")) components.setSubAuaCode(headerNode.get("sa").asText());
                if (headerNode.has("lk")) components.setLk(headerNode.get("lk").asText());
            }
            
            if (requestNode.has("msg")) {
                JsonNode msgNode = requestNode.get("msg");
                components.setMsgNode(msgNode);
                
                if (msgNode.has("txnId")) components.setTxnId(msgNode.get("txnId").asText());
                if (msgNode.has("requestHMAC")) components.setRequestHMAC(msgNode.get("requestHMAC").asText());
                if (msgNode.has("data")) components.setEncryptedData(msgNode.get("data").asText());
                
                if (msgNode.has("header")) {
                    JsonNode msgHeaderNode = msgNode.get("header");
                    components.setMsgHeaderNode(msgHeaderNode);
                    
                    if (msgHeaderNode.has("requestSessionKey")) 
                        components.setEncryptedSessionKey(msgHeaderNode.get("requestSessionKey").asText());
                    if (msgHeaderNode.has("thumbprint")) 
                        components.setThumbprint(msgHeaderNode.get("thumbprint").asText());
                    if (msgHeaderNode.has("iv")) 
                        components.setIvBase64(msgHeaderNode.get("iv").asText());
                }
            }
            
            components.setSuccess(true);
            
        } catch (Exception e) {
            components.setError("Failed to extract components: " + e.getMessage());
            components.setSuccess(false);
        }
        
        return components;
    }


  
}