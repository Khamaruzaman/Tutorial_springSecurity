package com.example.springSecurity.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.function.Function;
import java.nio.charset.StandardCharsets;

@Service
public class JWTService {

    private final String secretKey;

    public JWTService() throws NoSuchAlgorithmException {
        // Prefer a stable secret from environment for production
        String env = System.getenv("JWT_SECRET");
        if (env != null && !env.trim().isEmpty()) {
            // If env is already Base64, use it; otherwise Base64-encode the provided raw secret
            System.out.printf("Using JWT secret from environment variable.%n");
            String candidate;
            try {
                // try decoding - if this doesn't throw, assume it's valid Base64
                Decoders.BASE64.decode(env);
                candidate = env;
            } catch (Exception e) {
                candidate = Base64.getEncoder().encodeToString(env.getBytes(StandardCharsets.UTF_8));
            }
            secretKey = candidate;
        } else {
            System.out.printf("No JWT secret in environment; generating a random one.%n");
            KeyGenerator keyGenerator = KeyGenerator.getInstance("HmacSHA256");
            Key key = keyGenerator.generateKey();
            secretKey = Base64.getEncoder().encodeToString(key.getEncoded());
        }
    }

    public String generateToken(String username) {
        HashMap<String, Object> claims = new HashMap<>();

        long now = System.currentTimeMillis();
        long expirationTime = now + 1000 * 60 * 60 * 10; // 10 hours

        return Jwts.builder()
                .claims()
                .add(claims)
                .subject(username)
                .issuedAt(new Date(now))
                .expiration(new Date(expirationTime))
                .and()
                .signWith(getKey())
                .compact();
    }

    private SecretKey getKey() {
        System.out.println("secrete Key: " + secretKey);
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKey));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}
