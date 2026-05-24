package com.example.SpringSecurity.Security;

import com.example.SpringSecurity.Entities.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class AuthUtil {
    private String secretKey = "SfzDfxzffdsFfngfgdzfhavdkhbADJFBaljfdbLJBFLKJbkBLKbdkBVDKLbvdkNSKbvdkBSKVbvdskbSKV";

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));


    }
    public String generateAccessToken(User user) {
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId", user.getId().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000*60*10))
                .signWith(getSecretKey())
                .compact();
    }

    public String getUsername(String token) {
        Claims claims = Jwts.parser().verifyWith(getSecretKey())
                .build().parseSignedClaims(token).getPayload();
        return claims.getSubject();
    }
}
