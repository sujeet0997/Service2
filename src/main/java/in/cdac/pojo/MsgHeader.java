package in.cdac.pojo;

public class MsgHeader {
	private String alg;
    private String enc;
    private String requestSessionKey;
    private String thumbprint;
    private String iv;

    public String getAlg() { return alg; }
    public void setAlg(String alg) { this.alg = alg; }

    public String getEnc() { return enc; }
    public void setEnc(String enc) { this.enc = enc; }

    public String getRequestSessionKey() { return requestSessionKey; }
    public void setRequestSessionKey(String requestSessionKey) { this.requestSessionKey = requestSessionKey; }

    public String getThumbprint() { return thumbprint; }
    public void setThumbprint(String thumbprint) { this.thumbprint = thumbprint; }

    public String getIv() { return iv; }
    public void setIv(String iv) { this.iv = iv; }
}
