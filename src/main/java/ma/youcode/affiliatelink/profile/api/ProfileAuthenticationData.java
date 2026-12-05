package ma.youcode.affiliatelink.profile.api;

import ma.youcode.affiliatelink.profile.enums.Role;

public record ProfileAuthenticationData(
        Long id,
        String email,
        String passwordHash,
        Role role,
        boolean active,
        Integer tokenVersion) {
}