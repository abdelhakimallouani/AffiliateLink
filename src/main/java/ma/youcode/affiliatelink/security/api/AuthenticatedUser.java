package ma.youcode.affiliatelink.security.api;

import ma.youcode.affiliatelink.profile.enums.Role;

public record AuthenticatedUser(
        Long profileId,
        Role role
) {
}
