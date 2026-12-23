package com.belsemerch.mailing.service;
import com.belsemerch.mailing.persistence.entity.BelseUser;
import com.belsemerch.mailing.persistence.entity.RefreshToken;
import com.belsemerch.mailing.persistence.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

//Crea valida y reemplaza los refresh tokens
@Service
@RequiredArgsConstructor

public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${refresh-token.expiration-days}")
    private long expirationDays;

    public record RenewedSession(
            String email,
            IssuedRefreshToken refreshToken
    ) {}

    @Transactional
    public IssuedRefreshToken createSession(BelseUser user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(
                expirationDays,
                ChronoUnit.DAYS
        );

        String rawToken = generateRawToken();

        var refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setFamilyId(UUID.randomUUID());
        refreshToken.setCreatedAt(now);
        refreshToken.setExpiresAt(expiresAt);

        refreshTokenRepository.save(refreshToken);

        return new IssuedRefreshToken(rawToken, expiresAt);
    }

    private String generateRawToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String rawToken) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(rawToken.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is not available",
                    exception
            );
        }
    }

    public record IssuedRefreshToken(
            String value,
            Instant expiresAt
    ) {}

    @Transactional(noRollbackFor = BadCredentialsException.class)
    public RenewedSession renewSession(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new BadCredentialsException("Refresh token is required");
        }

        var currentToken = refreshTokenRepository
                .findByTokenHash(hashToken(rawToken))
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid refresh token")
                );

        Instant now = Instant.now();

        if (currentToken.getRevokedAt() != null) {
            refreshTokenRepository.revokeFamily(
                    currentToken.getFamilyId(),
                    now
            );

            throw new BadCredentialsException("Refresh token was revoked");
        }

        if (!currentToken.getExpiresAt().isAfter(now)) {
            throw new BadCredentialsException("Refresh token expired");
        }

        // Desactivamos el token anterior.
        currentToken.setRevokedAt(now);

        String newRawToken = generateRawToken();

        var newToken = new RefreshToken();
        newToken.setUser(currentToken.getUser());
        newToken.setTokenHash(hashToken(newRawToken));
        newToken.setFamilyId(currentToken.getFamilyId());
        newToken.setCreatedAt(now);

        // Conservamos el límite de 7 días desde el inicio de sesión.
        newToken.setExpiresAt(currentToken.getExpiresAt());

        refreshTokenRepository.save(newToken);

        return new RenewedSession(
                currentToken.getUser().getEmail(),
                new IssuedRefreshToken(
                        newRawToken,
                        newToken.getExpiresAt()
                )
        );
    }

    @Transactional
    public void revokeSession(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        refreshTokenRepository
                .findByTokenHash(hashToken(rawToken))
                .ifPresent(token ->
                        refreshTokenRepository.revokeFamily(
                                token.getFamilyId(),
                                Instant.now()
                        )
                );
    }
}
