package ma.youcode.affiliatelink.offer.api;

import java.math.BigDecimal;

public record CampaignPostbackInfo(
        Long campaignId,
        Long advertiserId,
        String remunerationModel,
        BigDecimal commissionAmount
) {
}