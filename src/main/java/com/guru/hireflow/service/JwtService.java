package com.guru.hireflow.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;

import java.util.Date;
import java.util.Base64;

import javax.crypto.SecretKey;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
    }

    public String generateToken(Long userId, String email) {

        SecretKey key = getSigningKey();

        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key)
                .compact();
    }

    public Claims extractClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        return extractClaims(token).get("userId", Long.class);
    }

    public boolean isTokenValid(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

/*secret → signing key
expiration → token lifetime */

/*
subject(email)	Identifies who the token belongs to
claim("userId", userId)	Stores the user's ID inside the token
issuedAt(...)	Records when the token was created
expiration(...)	Sets when it expires (24 hours)
signWith(key)	Cryptographically signs the token
compact()	Produces the final JWT string
*/

/*
getSigningKey()	Creates the cryptographic key from our secret
extractClaims()	Verifies signature and reads JWT payload
extractEmail()	Gets the email from the token
extractUserId()	Gets the user's ID from the token
isTokenValid()	Returns true if the token is valid; false if invalid or expired
*/
