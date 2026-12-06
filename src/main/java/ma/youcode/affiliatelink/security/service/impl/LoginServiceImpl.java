package ma.youcode.affiliatelink.security.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.common.exception.AccountNotActiveException;
import ma.youcode.affiliatelink.common.exception.InvalidCredentialsException;
import ma.youcode.affiliatelink.profile.api.ProfileApi;
import ma.youcode.affiliatelink.profile.dto.ProfileStatusResponseDTO;
import ma.youcode.affiliatelink.security.dto.request.LoginRequest;
import ma.youcode.affiliatelink.security.dto.response.AuthResponse;
import ma.youcode.affiliatelink.security.service.LoginService;
import ma.youcode.affiliatelink.security.service.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ProfileApi profileApi;

    @Override
    public AuthResponse login(LoginRequest requestDTO) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            requestDTO.email().trim().toLowerCase(),
                            requestDTO.password()));

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            String accessToken = jwtService.generateAccessToken(userDetails);

            ProfileStatusResponseDTO profile = profileApi.findProfileByEmail(userDetails.getUsername());

            return AuthResponse.builder()
                    .profile(profile)
                    .accessToken(accessToken)
                    .tokenType("Bearer")
                    .expiresIn(900)
                    .build();

        } catch (DisabledException exception) {
            throw new AccountNotActiveException("Your account is not active");

        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException("Invalid email or password");
        }
    }
}
