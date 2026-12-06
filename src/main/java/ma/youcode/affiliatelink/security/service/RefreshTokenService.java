package ma.youcode.affiliatelink.security.service;

import ma.youcode.affiliatelink.profile.entity.Profile;

public interface RefreshTokenService {

    String createRefreshToken(Profile profile);

    String refreshAccessToken(String refreshToken);

    void revokeRefreshToken(String refreshToken);
}