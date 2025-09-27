package in.cdac.pojo;

public class Msg {
	private MsgHeader header;
    private String data;
    private String requestHMAC;

    public MsgHeader getHeader() { return header; }
    public void setHeader(MsgHeader header) { this.header = header; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public String getRequestHMAC() { return requestHMAC; }
    public void setRequestHMAC(String requestHMAC) { this.requestHMAC = requestHMAC; }
}
