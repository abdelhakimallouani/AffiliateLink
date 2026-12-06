package ma.youcode.affiliatelink.security.dto.response;

import lombok.Builder;
import ma.youcode.affiliatelink.profile.dto.ProfileStatusResponseDTO;

@Builder
public record AuthResponse(
        ProfileStatusResponseDTO profile,
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        long refreshExpiresIn) {
}
