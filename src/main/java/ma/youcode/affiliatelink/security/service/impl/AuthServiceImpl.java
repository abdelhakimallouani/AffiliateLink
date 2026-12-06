package ma.youcode.affiliatelink.security.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ma.youcode.affiliatelink.profile.api.ProfileApi;
import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
import ma.youcode.affiliatelink.profile.dto.CreatePublisherRequest;
import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.PublisherResponse;
import ma.youcode.affiliatelink.security.dto.request.RegisterAdvertiserRequest;
import ma.youcode.affiliatelink.security.dto.request.RegisterPublisherRequest;
import ma.youcode.affiliatelink.security.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

    private final ProfileApi profileApi;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(ProfileApi profileApi, PasswordEncoder passwordEncoder) {
        this.profileApi = profileApi;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PublisherResponse registerPublisher(RegisterPublisherRequest request) {

        String passwordHash = passwordEncoder.encode(request.password());

        CreatePublisherRequest profileRequest = new CreatePublisherRequest(request.email(), request.firstName(),
                request.lastName(), request.niche(), request.bio(), request.country());

        return profileApi.registerPublisher(profileRequest, passwordHash);
    }

    @Override
    public AdvertiserResponse registerAdvertiser(RegisterAdvertiserRequest request) {

        String passwordHash = passwordEncoder.encode(request.password());

        CreateAdvertiserRequest profileRequest = new CreateAdvertiserRequest(request.email(), request.companyName(),
                request.sector(), request.website());

        return profileApi.registerAdvertiser(profileRequest, passwordHash);
    }
}
