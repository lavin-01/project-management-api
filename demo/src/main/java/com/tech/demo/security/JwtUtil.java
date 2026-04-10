package com.tech.demo.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    private final String SECRET_STRING = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"; // use env variable in production
    private final long EXPIRATION_TIME = 1000 * 60 * 60; // 1 hour
    private final SecretKey signingKey;

    public JwtUtil() {
        // With jjwt 0.12.x, we use Keys.hmacShaKeyFor directly
        this.signingKey = Keys.hmacShaKeyFor(SECRET_STRING.getBytes());
    }

    // Generate token
    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(this.signingKey) // Algorithm is now inferred from the key type
                .compact();
    }

    // Generate token with roles
    public String generateToken(String username, String... roles) {
        return Jwts.builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(this.signingKey)
                .compact();
    }

    // Extract username
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    // Extract roles from token
    public String[] extractRoles(String token) {
        Claims claims = extractClaims(token);
        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof java.util.List) {
            java.util.List<?> rolesList = (java.util.List<?>) rolesObj;
            return rolesList.stream()
                    .map(Object::toString)
                    .toArray(String[]::new);
        }
        return new String[0];
    }

    // Validate token
    public boolean validateToken(String token, String username) {
        return username.equals(extractUsername(token)) && !isTokenExpired(token);
    }

    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(this.signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }
}
