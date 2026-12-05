package ma.youcode.affiliatelink.profile.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ma.youcode.affiliatelink.profile.api.AdvertiserAvailability;
import ma.youcode.affiliatelink.profile.api.ProfileApi;
import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.PublisherResponse;
import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
import ma.youcode.affiliatelink.profile.dto.CreatePublisherRequest;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.repository.AdvertiserRepository;

@Service
@Transactional(readOnly = true)
public class ProfileApiImpl implements ProfileApi {

    private final AdvertiserRepository advertiserRepository;
    private final PublisherService publisherService;
    private final AdvertiserService advertiserService;

    public ProfileApiImpl(AdvertiserRepository advertiserRepository, PublisherService publisherService,
            AdvertiserService advertiserService) {

        this.advertiserRepository = advertiserRepository;
        this.publisherService = publisherService;
        this.advertiserService = advertiserService;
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
}
