package ma.youcode.affiliatelink.profile.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.profile.api.AdvertiserAvailability;
import ma.youcode.affiliatelink.profile.api.ProfileApi;
import ma.youcode.affiliatelink.profile.api.PublisherAccess;
import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.PublisherResponse;
import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.profile.entity.Publisher;
import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
import ma.youcode.affiliatelink.profile.dto.CreatePublisherRequest;
import ma.youcode.affiliatelink.profile.dto.ProfileStatusResponseDTO;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.repository.AdvertiserRepository;
import ma.youcode.affiliatelink.profile.repository.ProfileRepository;
import ma.youcode.affiliatelink.profile.repository.PublisherRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileApiImpl implements ProfileApi {

    private final AdvertiserRepository advertiserRepository;
    private final PublisherService publisherService;
    private final AdvertiserService advertiserService;
    private final ProfileRepository profileRepository;
    private final PublisherRepository publisherRepository;

    @Override
    public AdvertiserAvailability getAdvertiserAvailability(Long advertiserId) {
        return advertiserRepository.findById(advertiserId)
                .map(advertiser -> new AdvertiserAvailability(true, advertiser.getStatus() == ProfileStatus.ACTIVE))
                .orElse(new AdvertiserAvailability(false, false));
    }

    @Override
    @Transactional
    public PublisherResponse registerPublisher(CreatePublisherRequest request, String passwordHash) {

        return publisherService.registerPublisher(request, passwordHash);
    }

    @Override
    @Transactional
    public AdvertiserResponse registerAdvertiser(CreateAdvertiserRequest request, String passwordHash) {

        return advertiserService.registerAdvertiser(request, passwordHash);
    }

    @Override
    public ProfileStatusResponseDTO findProfileByEmail(String email) {

        Profile profile = profileRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        return ProfileStatusResponseDTO.builder()
                .id(profile.getId())
                .email(profile.getEmail())
                .status(profile.getStatus())
                .build();
    }

    @Override
    public Optional<PublisherAccess> findPublisherByEmail(String email) {
        return profileRepository.findByEmail(email)
                .filter(Publisher.class::isInstance)
                .map(Publisher.class::cast)
                .map(publisher -> new PublisherAccess(
                        publisher.getId(),
                        publisher.getStatus() == ProfileStatus.ACTIVE));
    }
}
