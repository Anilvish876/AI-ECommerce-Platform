
package com.anil.ecommerce.authenticationservice.service;

import com.anil.ecommerce.authenticationservice.entity.AppUser;
import com.anil.ecommerce.authenticationservice.entity.RefreshToken;
import com.anil.ecommerce.authenticationservice.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.anil.ecommerce.authenticationservice.exception.InvalidRefreshTokenException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long refreshTokenExpirationMs;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${refresh-token.expiration-ms}")
            long refreshTokenExpirationMs) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpirationMs = refreshTokenExpirationMs;
    }

    @Transactional
    public String createRefreshToken(AppUser user) {

        // Generate 32 cryptographically secure random bytes.
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        // Convert random bytes into a URL-safe token.
        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Store only the SHA-256 hash in the database.
        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(
                Instant.now().plusMillis(refreshTokenExpirationMs)
        );
        refreshToken.setRevoked(false);
        System.out.println("Creating refresh token for: " + user.getEmail());

        refreshTokenRepository.save(refreshToken);
        // Return the original token to the client only once.
        return rawToken;
    }

    public String hashToken(String rawToken) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(hashBytes);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available", ex
            );
        }
    }


    public RefreshToken verifyExpiration(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashAndRevokedFalse(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"
                        )
                );

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException(
                    "Invalid refresh token"
            );
        }

        return refreshToken;
    }

    @Transactional
    public RotationResult rotateRefreshToken(String rawToken) {

        RefreshToken oldToken = verifyExpiration(rawToken);

        AppUser user = oldToken.getUser();

        // Revoke the previously used refresh token.
        oldToken.setRevoked(true);

        refreshTokenRepository.save(oldToken);

        // Generate and persist a replacement token.
        String newRefreshToken = createRefreshToken(user);

        return new RotationResult(user, newRefreshToken);
    }

    public record RotationResult(
            AppUser user,
            String rawToken
    ) {
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository
                .findByTokenHashAndRevokedFalse(tokenHash)
                .ifPresent(refreshToken -> {
                    refreshToken.setRevoked(true);
                    refreshTokenRepository.save(refreshToken);
                });
    }
}
