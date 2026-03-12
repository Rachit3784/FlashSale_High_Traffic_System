package com.heavytrafficsale.system.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    // Naye version mein key kam se kam 32 characters ki honi chahiye
    private final String SECRET_STRING = "YourUltraSecretKeyForFlashSaleProjectMustBeLongEnough";
    private final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    public String generateToken(String email) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10 Hours
                .signWith(SECRET_KEY)
                .compact();
    }

    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(SECRET_KEY) // Naye version mein verifyWith() use hota hai
                .build()
                .parseSignedClaims(token) // parseClaimsJws() ki jagah ye aa gaya hai
                .getPayload()
                .getSubject();
    }
}