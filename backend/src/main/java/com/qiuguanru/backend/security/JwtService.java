package com.qiuguanru.backend.security;

import com.qiuguanru.backend.account.Account;
import com.qiuguanru.backend.account.Role;
import com.qiuguanru.backend.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
    private final SecretKey key;
    private final long ttlHours;

    public JwtService(AppProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
        this.ttlHours = properties.getJwt().getTtlHours();
    }

    public String generate(Account account) {
        Instant now = Instant.now();
        Instant exp = now.plus(ttlHours, ChronoUnit.HOURS);

        return Jwts.builder()
                .subject(String.valueOf(account.getId()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .claims(Map.of(
                        "username", account.getUsername(),
                        "role", account.getRole().name()
                ))
                .signWith(key)
                .compact();
    }

    public AuthUser parse(String token) {
        Claims claims = Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token)
                .getPayload();

        Long userId = Long.parseLong(claims.getSubject());
        String username = String.valueOf(claims.get("username"));
        Role role = Role.valueOf(String.valueOf(claims.get("role")));
        return new AuthUser(userId, username, role);
    }
}

