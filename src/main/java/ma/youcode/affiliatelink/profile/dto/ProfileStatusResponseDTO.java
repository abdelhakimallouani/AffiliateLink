package ma.youcode.affiliatelink.profile.dto;

import lombok.Builder;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;

@Builder
public record ProfileStatusResponseDTO(
        Long id,
        String email,
        ProfileStatus status) {
}
