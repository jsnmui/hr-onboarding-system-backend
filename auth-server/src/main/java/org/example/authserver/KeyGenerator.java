package org.example.authserver;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

public class KeyGenerator {
    public static void main(String[] args) {
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS512); // generates a secure 512-bit key
        String base64Key = Encoders.BASE64.encode(key.getEncoded());
        System.out.println("Your secure JWT secret key:");
        System.out.println(base64Key);
    }
}

