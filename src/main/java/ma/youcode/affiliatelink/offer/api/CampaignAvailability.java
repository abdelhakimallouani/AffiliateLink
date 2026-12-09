package ma.youcode.affiliatelink.offer.api;

public record CampaignAvailability(
        Long campaignId,
        boolean exists,
        boolean active
) {}
