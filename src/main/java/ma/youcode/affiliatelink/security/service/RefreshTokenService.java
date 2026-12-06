package ma.youcode.affiliatelink.security.service;

import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.security.dto.response.RefreshTokenResponse;

public interface RefreshTokenService {

    String createRefreshToken(Profile profile);

    void revokeRefreshToken(String refreshToken);

    RefreshTokenResponse refreshAccessToken(String refreshToken);
}