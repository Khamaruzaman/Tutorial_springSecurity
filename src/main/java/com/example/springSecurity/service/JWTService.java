package com.example.springSecurity.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;

@Service
public class JWTService {

    private String secreteKey;

    public JWTService() throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("HmacSHA256");
        Key key = keyGenerator.generateKey();
        secreteKey = Base64.getEncoder().encodeToString(key.getEncoded());
    }

    public String generateToken(String username) {
        HashMap<String, Object> claims = new HashMap<>();

        return Jwts.builder()
                .claims()
                .add(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60))
                .and()
                .signWith(getKey())
                .compact();
    }

    private Key getKey() {
        System.out.println("secrete Key: " + secreteKey);
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreteKey));
    }
}
