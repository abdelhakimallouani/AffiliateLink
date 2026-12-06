package ma.youcode.affiliatelink.security.service;

import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.PublisherResponse;
import ma.youcode.affiliatelink.security.dto.request.RegisterAdvertiserRequest;
import ma.youcode.affiliatelink.security.dto.request.RegisterPublisherRequest;

public interface AuthService {

    PublisherResponse registerPublisher(RegisterPublisherRequest request);

    AdvertiserResponse registerAdvertiser(RegisterAdvertiserRequest request);
}