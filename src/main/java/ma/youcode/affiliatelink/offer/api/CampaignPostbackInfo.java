package ma.youcode.affiliatelink.offer.api;

public record CampaignPostbackInfo(
    Long campaignId,
    Long advertiserId,
    String remunerationModel
) {}
