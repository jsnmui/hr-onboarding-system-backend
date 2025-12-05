package org.example.authserver;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

public class KeyGenerator256 {
    public static void main(String[] args) {
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS256); // 256-bit key
        String base64Key = Encoders.BASE64.encode(key.getEncoded());
        System.out.println("HS256 Base64 Key:");
        System.out.println(base64Key);
    }
}

