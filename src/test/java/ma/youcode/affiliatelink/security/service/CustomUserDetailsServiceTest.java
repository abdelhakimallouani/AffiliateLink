
package ma.youcode.affiliatelink.security.service;

import ma.youcode.affiliatelink.profile.entity.Profile;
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

        when(profileRepository.findByEmail(anyString()))
                .thenReturn(Optional.of(profile));

        // Act
        UserDetails result =
                service.loadUserByUsername("publisher@gmail.com");

        // Assert
        assertNotNull(result);
        assertEquals("publisher@gmail.com", result.getUsername());

        verify(profileRepository)
                .findByEmail("publisher@gmail.com");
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