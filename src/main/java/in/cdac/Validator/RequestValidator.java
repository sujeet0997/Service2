package in.cdac.Validator;

import in.cdac.pojo.RequestWrapper;
import in.cdac.pojo.Header;
import in.cdac.pojo.Msg;
import in.cdac.pojo.MsgHeader;

public class RequestValidator {

    /**
     * Validates a RequestWrapper object.
     * Ensures required fields are present and non-empty.
     *
     * @param request The request object to validate
     * @return true if valid, false otherwise
     */
    public static boolean validateRequest(RequestWrapper request) {
        if (request == null) return false;

        // Validate top-level header
        Header header = request.getHeader();
        if (header == null) return false;
        if (isEmpty(header.getVer()) || isEmpty(header.getMsgId()) || isEmpty(header.getAction())
                || isEmpty(header.getTid()) || isEmpty(header.getAc()) || isEmpty(header.getSa())
                || isEmpty(header.getLk()) || header.getTotalCount() < 1) {
            return false;
        }

        // Validate message
        Msg msg = request.getMsg();
        if (msg == null) return false;

        MsgHeader msgHeader = msg.getHeader();
        if (msgHeader == null) return false;
        if (isEmpty(msgHeader.getAlg()) || isEmpty(msgHeader.getEnc())
                || isEmpty(msgHeader.getRequestSessionKey()) || isEmpty(msgHeader.getThumbprint())
                || isEmpty(msgHeader.getIv())) {
            return false;
        }

        // Validate data and signature
        if (isEmpty(msg.getData()) || isEmpty(msg.getRequestHMAC()) || isEmpty(request.getSignature())) {
            return false;
        }

        return true; // All checks passed
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
