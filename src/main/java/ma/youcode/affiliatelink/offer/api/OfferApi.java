package ma.youcode.affiliatelink.offer.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OfferApi {

    CampaignAvailability getCampaignAvailability(Long campaignId);

    Optional<CampaignTrackingInfo> getCampaignTrackingInfo(Long campaignId);

    Optional<CampaignPostbackInfo> getCampaignPostbackInfo(Long campaignId);

    Optional<BigDecimal> getCampaignBudget(Long campaignId);

    List<AdvertiserCampaignInfo> getCampaignsByAdvertiserId(Long advertiserId);

    Optional<CampaignDashboardInfo> getCampaignDashboardInfo(Long campaignId);

}
