package com.elleined.pointofsaleapi.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.function.Function;

@Service
public class JWTService {
    private static final String BEARER_PREFIX = "Bearer ";

    private final SecretKey signInKey;
    private final long expiration;

    public JWTService(@Value("${application.security.jwt.secret}") String secret,
                      @Value("${application.security.jwt.expiration}") long expiration) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.signInKey = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(String email) {
        Instant now = Instant.now();
        return Jwts.builder()
                .claims(new HashMap<>())
                .subject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expiration)))
                .signWith(signInKey)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        String rawToken = stripBearerPrefix(token);
        String email = extractClaim(rawToken, Claims::getSubject);
        return email.equals(userDetails.getUsername()) && !isTokenExpired(rawToken);
    }

    private boolean isTokenExpired(String rawToken) {
        return extractExpiration(rawToken).toInstant().isBefore(Instant.now());
    }

    private Date extractExpiration(String rawToken) {
        return extractClaim(rawToken, Claims::getExpiration);
    }

    private Claims extractAllClaims(String rawToken) {
        return Jwts.parser()
                .verifyWith(signInKey)
                .build()
                .parseSignedClaims(rawToken)
                .getPayload();
    }

    public String getEmail(String token) {
        return extractClaim(stripBearerPrefix(token), Claims::getSubject);
    }

    private String stripBearerPrefix(String token) {
        if (token == null || !token.startsWith(BEARER_PREFIX)) {
            throw new IllegalArgumentException("Invalid Authorization header: expected Bearer token");
        }
        return token.substring(BEARER_PREFIX.length());
    }
}