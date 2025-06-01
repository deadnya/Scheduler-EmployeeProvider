package com.example.service.common.security;

import com.example.service.entity.Token;
import com.example.service.entity.User;
import com.example.service.repository.TokenRepository;
import com.example.service.service.UUIDService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

/**
 * Service for handling JWT token operations including generation, validation, and management.
 * <p>
 * This service provides functionality for creating access and refresh tokens, validating tokens,
 * managing token persistence, and cleaning up expired tokens. It integrates with the token repository
 * to track token validity and logout status.
 * </p>
 *
 * <p>Key responsibilities include:
 * <ul>
 *   <li>Generating JWT tokens with configurable expiration times</li>
 *   <li>Extracting claims and validating tokens</li>
 *   <li>Managing token revocation and cleanup</li>
 *   <li>Handling refresh token operations</li>
 *   <li>Scheduled cleanup of expired tokens</li>
 * </ul>
 * </p>
 */
@Component
@RequiredArgsConstructor
public class JwtTokenService {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-expiration-ms}")
    private long accessExpirationMs;

    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    private final TokenRepository tokenRepository;
    private final UUIDService uuidService;

    public String generateAccessToken(User user) {
        return generateToken(user, accessExpirationMs);
    }

    public String generateRefreshToken(User user) {
        return generateToken(user, refreshExpirationMs );
    }

    private String generateToken(User user, long expireTime) {
        return Jwts
                .builder()
                .subject(user.getLogin().getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expireTime ))
                .signWith(getSigningKey())
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isValid(String token, UserDetails user) {
        String username = extractUsername(token);

        boolean validToken = tokenRepository
                .findByAccessToken(token)
                .map(t -> !t.isLoggedOut())
                .orElse(false);

        return (username.equals(user.getUsername())) && isTokenExpired(token) && validToken;
    }

    public boolean isValidRefreshToken(String token, User user) {
        String username = extractUsername(token);

        boolean validRefreshToken = tokenRepository
                .findByRefreshToken(token)
                .map(t -> !t.isLoggedOut())
                .orElse(false);

        return (username.equals(user.getLogin().getUsername())) && isTokenExpired(token) && validRefreshToken;
    }

    private boolean isTokenExpired(String token) {
        return !extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64URL.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @Scheduled(fixedRateString = "${app.jwt.expired-tokens-cleanup-ms}")
    public void cleanupExpiredTokens() {
        tokenRepository.deleteByExpirationDateBefore(Instant.now());
    }

    public void revokeToken(String accessToken) {
        tokenRepository.findByAccessToken(accessToken)
                .ifPresent(token -> {
                    token.setLoggedOut(true);
                    tokenRepository.save(token);
                });
    }

    public void revokeAllTokens(User user) {
        List<Token> tokens = tokenRepository.findAllByUserAndLoggedOutFalse(user);
        tokens.forEach(token -> {
            token.setLoggedOut(true);
            tokenRepository.save(token);
        });
    }

    public Token saveToken(User user, String accessToken, String refreshToken) {
        Token token = new Token();
        token.setId(uuidService.getRandomUUID());
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);
        token.setUser(user);
        token.setLoggedOut(false);
        token.setExpirationDate(extractExpiration(accessToken).toInstant());
        return tokenRepository.save(token);
    }
}