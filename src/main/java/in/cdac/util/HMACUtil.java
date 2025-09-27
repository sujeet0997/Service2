package in.cdac.util;

import org.bouncycastle.util.encoders.Base64;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

public class HMACUtil {
    
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    public static String generateHMAC(String data, String secretKey) throws NoSuchAlgorithmException, InvalidKeyException {
        SecretKey key = new SecretKeySpec(secretKey.getBytes(), HMAC_ALGORITHM);
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(key);
        
        byte[] hmacBytes = mac.doFinal(data.getBytes());
        return Base64.toBase64String(hmacBytes);
    }

    public static boolean verifyHMAC(String data, String receivedHMAC, String secretKey) 
            throws NoSuchAlgorithmException, InvalidKeyException {
        String calculatedHMAC = generateHMAC(data, secretKey);
        return calculatedHMAC.equals(receivedHMAC);
    }
}