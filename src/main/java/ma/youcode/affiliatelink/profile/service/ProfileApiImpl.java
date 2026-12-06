package ma.youcode.affiliatelink.profile.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ma.youcode.affiliatelink.profile.api.AdvertiserAvailability;
import ma.youcode.affiliatelink.profile.api.ProfileApi;
import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.PublisherResponse;
import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
import ma.youcode.affiliatelink.profile.dto.CreatePublisherRequest;
import ma.youcode.affiliatelink.profile.dto.ProfileStatusResponseDTO;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.repository.AdvertiserRepository;
import ma.youcode.affiliatelink.profile.repository.ProfileRepository;

@Service
@Transactional(readOnly = true)
public class ProfileApiImpl implements ProfileApi {

    private final AdvertiserRepository advertiserRepository;
    private final PublisherService publisherService;
    private final AdvertiserService advertiserService;
    private final ProfileRepository profileRepository;

    public ProfileApiImpl(AdvertiserRepository advertiserRepository, PublisherService publisherService,
            AdvertiserService advertiserService, ProfileRepository profileRepository) {

        this.advertiserRepository = advertiserRepository;
        this.publisherService = publisherService;
        this.advertiserService = advertiserService;
        this.profileRepository = profileRepository;
    }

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
}
