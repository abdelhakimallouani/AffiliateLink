package ma.youcode.affiliatelink.offer.api;

import java.util.Optional;

public interface OfferApi {

    CampaignAvailability getCampaignAvailability(Long campaignId);

    Optional<CampaignTrackingInfo> getCampaignTrackingInfo(Long campaignId);

    Optional<CampaignPostbackInfo> getCampaignPostbackInfo(Long campaignId);

}
