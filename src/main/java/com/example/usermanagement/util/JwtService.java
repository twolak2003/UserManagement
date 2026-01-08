package com.example.usermanagement.util;

import com.example.usermanagement.model.User;
import com.example.usermanagement.config.JwtConfig;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    private final JwtConfig config;

    public String generateToken(User userDetails) {
        log.info("What do I have: "+config.getSecretKey());
        return Jwts.builder()
                .setSubject(userDetails.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + config.getExpiration()))
                .signWith(Keys.hmacShaKeyFor(config.getSecretKey().getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        log.info("What do I have: "+config.getSecretKey());
        return Jwts.parserBuilder()
                .setSigningKey(config.getSecretKey().getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public boolean isValid(String token, User userDetails) {
        log.info("What do I have: "+config.getSecretKey());
        return userDetails.getEmail().equals(extractUsername(token))
                && !isExpired(token);
    }

    private boolean isExpired(String token) {
        log.info("What do I have: "+config.getSecretKey());
        return Jwts.parserBuilder()
                .setSigningKey(config.getSecretKey().getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration()
                .before(new Date());
    }
}
