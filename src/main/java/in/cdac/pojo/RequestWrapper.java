package in.cdac.pojo;

public class RequestWrapper {
	
	private String signature;
    private Header header;
    private Msg msg;

    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }

    public Header getHeader() { return header; }
    public void setHeader(Header header) { this.header = header; }

    public Msg getMsg() { return msg; }
    public void setMsg(Msg msg) { this.msg = msg; }
    @Override
	public String toString() {
		return "RequestWrapper [signature=" + signature + ", header=" + header + ", msg=" + msg + ", getSignature()="
				+ getSignature() + ", getHeader()=" + getHeader() + ", getMsg()=" + getMsg() + ", getClass()="
				+ getClass() + ", hashCode()=" + hashCode() + ", toString()=" + super.toString() + "]";
	}
}
