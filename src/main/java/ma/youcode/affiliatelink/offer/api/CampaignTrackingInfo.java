package ma.youcode.affiliatelink.offer.api;

public record CampaignTrackingInfo(
        Long campaignId,
        boolean active,
        String landingUrl
) {
}