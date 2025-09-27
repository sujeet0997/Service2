package in.cdac.pojo;

import com.fasterxml.jackson.databind.JsonNode;

public class DecryptionComponents {
    private boolean success;
    private String error;
    private JsonNode requestNode;
    private JsonNode headerNode;
    private JsonNode msgNode;
    private JsonNode msgHeaderNode;
    private String signature;
    private String headerJson;
    private String auaCode;
    private String subAuaCode;
    private String lk;
    private String txnId;
    private String requestHMAC;
    private String encryptedData;
    private String encryptedSessionKey;
    private String thumbprint;
    private String ivBase64;
    
    // Getters and setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
    public JsonNode getRequestNode() { return requestNode; }
    public void setRequestNode(JsonNode requestNode) { this.requestNode = requestNode; }
    public JsonNode getHeaderNode() { return headerNode; }
    public void setHeaderNode(JsonNode headerNode) { this.headerNode = headerNode; }
    public JsonNode getMsgNode() { return msgNode; }
    public void setMsgNode(JsonNode msgNode) { this.msgNode = msgNode; }
    public JsonNode getMsgHeaderNode() { return msgHeaderNode; }
    public void setMsgHeaderNode(JsonNode msgHeaderNode) { this.msgHeaderNode = msgHeaderNode; }
    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
    public String getHeaderJson() { return headerJson; }
    public void setHeaderJson(String headerJson) { this.headerJson = headerJson; }
    public String getAuaCode() { return auaCode; }
    public void setAuaCode(String auaCode) { this.auaCode = auaCode; }
    public String getSubAuaCode() { return subAuaCode; }
    public void setSubAuaCode(String subAuaCode) { this.subAuaCode = subAuaCode; }
    public String getLk() { return lk; }
    public void setLk(String lk) { this.lk = lk; }
    public String getTxnId() { return txnId; }
    public void setTxnId(String txnId) { this.txnId = txnId; }
    public String getRequestHMAC() { return requestHMAC; }
    public void setRequestHMAC(String requestHMAC) { this.requestHMAC = requestHMAC; }
    public String getEncryptedData() { return encryptedData; }
    public void setEncryptedData(String encryptedData) { this.encryptedData = encryptedData; }
    public String getEncryptedSessionKey() { return encryptedSessionKey; }
    public void setEncryptedSessionKey(String encryptedSessionKey) { this.encryptedSessionKey = encryptedSessionKey; }
    public String getThumbprint() { return thumbprint; }
    public void setThumbprint(String thumbprint) { this.thumbprint = thumbprint; }
    public String getIvBase64() { return ivBase64; }
    public void setIvBase64(String ivBase64) { this.ivBase64 = ivBase64; }
}
