package ma.youcode.affiliatelink.profile.api;

import java.util.Optional;

import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
import ma.youcode.affiliatelink.profile.dto.CreatePublisherRequest;
import ma.youcode.affiliatelink.profile.dto.ProfileStatusResponseDTO;
import ma.youcode.affiliatelink.profile.dto.PublisherResponse;

public interface ProfileApi {

    AdvertiserAvailability getAdvertiserAvailability(Long advertiserId);

    PublisherResponse registerPublisher(CreatePublisherRequest request, String passwordHash);

    AdvertiserResponse registerAdvertiser(CreateAdvertiserRequest request, String passwordHash);

    ProfileStatusResponseDTO findProfileByEmail(String email);

    Optional<PublisherAccess> findPublisherByEmail(String email);

}