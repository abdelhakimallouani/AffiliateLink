package ma.youcode.affiliatelink.security.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.common.exception.InvalidTokenException;
import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.security.dto.response.RefreshTokenResponse;
import ma.youcode.affiliatelink.security.entity.RefreshToken;
import ma.youcode.affiliatelink.security.repository.RefreshTokenRepository;
import ma.youcode.affiliatelink.security.service.JwtService;
import ma.youcode.affiliatelink.security.service.RefreshTokenService;
import ma.youcode.affiliatelink.security.util.RefreshTokenGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Value("${refresh-token.expiration}")
    private long refreshTokenExpiration;

    @Override
    @Transactional
    public String createRefreshToken(Profile profile) {

        String rawToken = refreshTokenGenerator.generate();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(refreshTokenGenerator.hash(rawToken));
        refreshToken.setProfile(profile);
        refreshToken.setExpiresAt(
                Instant.now().plusMillis(refreshTokenExpiration));

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    @Override
    @Transactional
    public RefreshTokenResponse refreshAccessToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidTokenException("Refresh token is required.");
        }

        String tokenHash = refreshTokenGenerator.hash(rawToken);

        RefreshToken storedToken = refreshTokenRepository
                .findByTokenHashAndRevokedFalse(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid or revoked."));

        if (storedToken.getExpiresAt().isBefore(Instant.now())) {
            storedToken.setRevoked(true);
            refreshTokenRepository.save(storedToken);

            throw new InvalidTokenException("Refresh token has expired.");
        }

        Profile profile = storedToken.getProfile();

        if (profile.getStatus() != ProfileStatus.ACTIVE) {
            storedToken.setRevoked(true);
            refreshTokenRepository.save(storedToken);

            throw new InvalidTokenException("Account is not active.");
        }

        // Revoke the old refresh token.
        storedToken.setRevoked(true);

        // Generate a new refresh token.
        String newRefreshToken = createRefreshToken(profile);

        // Generate a new access token.
        UserDetails userDetails = userDetailsService.loadUserByUsername(profile.getEmail());

        String newAccessToken = jwtService.generateAccessToken(userDetails);

        return new RefreshTokenResponse(
                newAccessToken,
                newRefreshToken,
                "Bearer",
                900,
                refreshTokenExpiration / 1000);
    }

    @Override
    @Transactional
    public void revokeRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidTokenException("Refresh token is required.");
        }

        String tokenHash = refreshTokenGenerator.hash(rawToken);

        RefreshToken storedToken = refreshTokenRepository
                .findByTokenHashAndRevokedFalse(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid or already revoked."));

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);
    }
}
