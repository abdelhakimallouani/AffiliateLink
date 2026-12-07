
package ma.youcode.affiliatelink.security.service;

import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.enums.Role;
import ma.youcode.affiliatelink.profile.repository.ProfileRepository;
import ma.youcode.affiliatelink.security.service.impl.CustomUserDetailsService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomUserDetailsServiceTest {

    private ProfileRepository profileRepository;
    private CustomUserDetailsService service;

    @BeforeEach
    void setUp() {
        profileRepository = mock(ProfileRepository.class);

        service = new CustomUserDetailsService(profileRepository);
    }

    @Test
    void shouldLoadUserByEmail() {

        // Arrange
        Profile profile = mock(Profile.class);

        when(profile.getEmail())
                .thenReturn("publisher@gmail.com");

        when(profile.getPasswordHash())
                .thenReturn("$2a$10$encodedPassword");

        when(profile.getRole())
                .thenReturn(Role.PUBLISHER);

        when(profile.getStatus())
                .thenReturn(ProfileStatus.ACTIVE);

        when(profileRepository.findByEmailIgnoreCase("publisher@gmail.com"))
                .thenReturn(Optional.of(profile));

        // Act
        UserDetails result = service.loadUserByUsername("publisher@gmail.com");

        // Assert
        assertNotNull(result);
        assertEquals("publisher@gmail.com", result.getUsername());
        assertEquals("$2a$10$encodedPassword", result.getPassword());
        assertTrue(result.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_PUBLISHER")));

        verify(profileRepository)
                .findByEmailIgnoreCase("publisher@gmail.com");
    }


    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        when(profileRepository.findByEmail("unknown@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername("unknown@gmail.com"));
    }
}