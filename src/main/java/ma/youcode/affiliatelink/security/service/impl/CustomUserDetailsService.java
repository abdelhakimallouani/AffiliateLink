package ma.youcode.affiliatelink.security.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.repository.ProfileRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final ProfileRepository profileRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Profile profile = profileRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));

        return User.builder()
                .username(profile.getEmail())
                .password(profile.getPasswordHash())
                .authorities("ROLE_" + profile.getRole().name())
                .disabled(profile.getStatus() != ProfileStatus.ACTIVE)
                .build();
    }
}
