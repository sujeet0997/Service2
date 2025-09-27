package in.cdac.util;

import java.io.InputStream;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Security;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.TimeZone;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public class EncryptionRSA {

    private static final String JCE_PROVIDER = "BC";
    private static final String ASYMMETRIC_ALGO = "RSA/ECB/PKCS1Padding";
    private static final int SYMMETRIC_KEY_SIZE = 256;
    private static final String CERTIFICATE_TYPE = "X.509";

    private final PublicKey publicKey;
    private final X509Certificate certificate;
    private final Date certExpiryDate;

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    public EncryptionRSA(@Value("${rsa.certificate.path}") String certificatePath) throws Exception {
        Resource resource = new FileSystemResource(certificatePath);
        try (InputStream in = resource.getInputStream()) {
            CertificateFactory certFactory = CertificateFactory.getInstance(CERTIFICATE_TYPE, JCE_PROVIDER);
            X509Certificate cert = (X509Certificate) certFactory.generateCertificate(in);
            this.publicKey = cert.getPublicKey();
            this.certExpiryDate = cert.getNotAfter();
            this.certificate = cert;
        }
    }

    /**
     * Generate a new AES session key.
     */
    public byte[] generateSessionKey() throws Exception {
        KeyGenerator kgen = KeyGenerator.getInstance("AES", JCE_PROVIDER);
        kgen.init(SYMMETRIC_KEY_SIZE);
        SecretKey key = kgen.generateKey();
        return key.getEncoded();
    }

    /**
     * Encrypt the session key using the RSA public key.
     */
    public byte[] encryptUsingPublicKey(byte[] data) throws Exception {
        Cipher pkCipher = Cipher.getInstance(ASYMMETRIC_ALGO, JCE_PROVIDER);
        pkCipher.init(Cipher.ENCRYPT_MODE, publicKey);
        return pkCipher.doFinal(data);
    }

    /**
     * Certificate identifier (expiry date in yyyymmdd).
     */
    public String getCertificateIdentifier() {
        SimpleDateFormat ciDateFormat = new SimpleDateFormat("yyyyMMdd");
        ciDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        return ciDateFormat.format(this.certExpiryDate);
    }

    /**
     * Helper to encrypt and return Base64 string.
     */
    public String encryptSessionKeyToBase64(byte[] sessionKey) throws Exception {
        return Base64.getEncoder().encodeToString(encryptUsingPublicKey(sessionKey));
    }

    /**
     * Extract RSA Public Key from certificate.
     */
    public RSAPublicKey getRsaPublicKey() {
        if (this.publicKey instanceof RSAPublicKey) {
            return (RSAPublicKey) this.publicKey;
        }
        throw new IllegalStateException("The loaded certificate does not contain an RSA public key");
    }

    /**
     * Encrypt a SecretKey using a given RSAPublicKey and return Base64.
     */
    public static String encryptSessionKeyCertificate(SecretKey sessionKey, RSAPublicKey rsaPublicKey) throws Exception {
        byte[] sessionKeyBytes = sessionKey.getEncoded();
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, rsaPublicKey);
        byte[] encryptedKey = cipher.doFinal(sessionKeyBytes);
        return Base64.getEncoder().encodeToString(encryptedKey);
    }

    /**
     * Extract SHA-1 thumbprint of the certificate.
     */
    public String getCertificateThumbprint() throws Exception {
        byte[] encoded = certificate.getEncoded();
        MessageDigest md = MessageDigest.getInstance("SHA-1"); // use "SHA-256" for SHA-256 thumbprint
        byte[] digest = md.digest(encoded);

        // Convert to hex string
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
    public SecretKey decryptSessionKey(String encryptedSessionKeyBase64) throws Exception {
        byte[] encryptedKeyBytes = Base64.getDecoder().decode(encryptedSessionKeyBase64);

        Cipher cipher = Cipher.getInstance(ASYMMETRIC_ALGO, JCE_PROVIDER); // same algo: RSA/ECB/PKCS1Padding
        cipher.init(Cipher.DECRYPT_MODE, publicKey); // MUST be private key
        byte[] decryptedKeyBytes = cipher.doFinal(encryptedKeyBytes);

        return new SecretKeySpec(decryptedKeyBytes, "AES");
    }


}
