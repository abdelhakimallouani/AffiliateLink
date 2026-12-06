package ma.youcode.affiliatelink.security.dto.response;

import ma.youcode.affiliatelink.profile.dto.ProfileStatusResponseDTO;

public record LoginResponse(
        ProfileStatusResponseDTO profile,
        String accessToken,
        String refreshToken) {

}
