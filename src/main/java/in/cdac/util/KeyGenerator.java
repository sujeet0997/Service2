package in.cdac.util;

import org.bouncycastle.util.encoders.Base64;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;

public class KeyGenerator {
    
    public static void main(String[] args) throws Exception {
        // Generate RSA key pair
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
        keyGen.initialize(2048);
        KeyPair keyPair = keyGen.generateKeyPair();
        
        PrivateKey privateKey = keyPair.getPrivate();
        PublicKey publicKey = keyPair.getPublic();
        
        // Convert to Base64
        String privateKeyBase64 = Base64.toBase64String(privateKey.getEncoded());
        String publicKeyBase64 = Base64.toBase64String(publicKey.getEncoded());
        
        System.out.println("=== RSA PRIVATE KEY (Base64) ===");
        System.out.println(privateKeyBase64);
        System.out.println("\n=== RSA PUBLIC KEY (Base64) ===");
        System.out.println(publicKeyBase64);
        
        System.out.println("\n=== application.properties configuration ===");
        System.out.println("rsa.private.key=" + privateKeyBase64);
        System.out.println("rsa.public.key=" + publicKeyBase64);
    }
}