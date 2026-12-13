package ma.youcode.affiliatelink.offer.api;

import java.math.BigDecimal;

public record CampaignTrackingInfo(
                Long campaignId,
                boolean active,
                String landingUrl,
                String remunerationModel,
                BigDecimal commissionAmount) {
}
