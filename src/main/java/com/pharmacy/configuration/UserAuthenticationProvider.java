package com.pharmacy.configuration;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.pharmacy.Enum.Role;

import jakarta.annotation.PostConstruct;

@Component
public class UserAuthenticationProvider {

    private static final Logger logger = LoggerFactory.getLogger(UserAuthenticationProvider.class);
    private static final long TOKEN_VALIDITY_MS = 24 * 60 * 60 * 1000; // 24 hours
    private static final String SECRET_KEY = "your-256-bit-secret-pharmacy-key-123456";

    private Algorithm algorithm;

    @PostConstruct
    public void init() {
        this.algorithm = Algorithm.HMAC256(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
        logger.info("JWT Algorithm initialized");
    }

    // ─── Generate Token (Email + Role) ───────────────────────────────────────
    public String createToken(String email, Role role) {
        return JWT.create()
                .withSubject(email)                        // email as subject
                .withClaim("role", role.name())            // role stored in claim
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + TOKEN_VALIDITY_MS))
                .sign(algorithm);
    }

    // ─── Validate Token ───────────────────────────────────────────────────────
    public Authentication validateToken(String token) {
        try {
            JWTVerifier verifier = JWT.require(algorithm).build();
            DecodedJWT jwt = verifier.verify(token);

            String email = jwt.getSubject();
            String role  = jwt.getClaim("role").asString();

            if (role == null || role.isBlank()) {
                throw new BadCredentialsException("No role found in token");
            }

            return new UsernamePasswordAuthenticationToken(
                    email,
                    null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
            );
        } catch (JWTVerificationException e) {
            logger.warn("Invalid JWT token: {}", e.getMessage());
            throw new BadCredentialsException("Invalid or expired JWT token", e);
        }
    }

    // ─── Extract Email from Token ─────────────────────────────────────────────
    public String extractEmail(String token) {
        return JWT.require(algorithm).build().verify(token).getSubject();
    }

    // ─── Extract Role from Token ──────────────────────────────────────────────
    public String extractRole(String token) {
        return JWT.require(algorithm).build().verify(token).getClaim("role").asString();
    }
}