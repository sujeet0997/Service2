package in.cdac.pojo;

public class Header {
	private String ver;
    private String msgId;
    private String msgTs;
    private String action;
    private String tid;
    private String ac;
    private String sa;
    private String lk;
    private int totalCount;
    private boolean isMsgEncrypted;

    public String getVer() { return ver; }
    public void setVer(String ver) { this.ver = ver; }

    public String getMsgId() { return msgId; }
    public void setMsgId(String msgId) { this.msgId = msgId; }

    public String getMsgTs() { return msgTs; }
    public void setMsgTs(String msgTs) { this.msgTs = msgTs; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTid() { return tid; }
    public void setTid(String tid) { this.tid = tid; }

    public String getAc() { return ac; }
    public void setAc(String ac) { this.ac = ac; }

    public String getSa() { return sa; }
    public void setSa(String sa) { this.sa = sa; }

    public String getLk() { return lk; }
    public void setLk(String lk) { this.lk = lk; }

    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }

    public boolean isMsgEncrypted() { return isMsgEncrypted; }
    public void setMsgEncrypted(boolean msgEncrypted) { isMsgEncrypted = msgEncrypted; }

}
