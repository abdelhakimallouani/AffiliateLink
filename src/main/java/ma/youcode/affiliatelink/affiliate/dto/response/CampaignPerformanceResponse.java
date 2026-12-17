package ma.youcode.affiliatelink.affiliate.dto.response;

import java.math.BigDecimal;

public record CampaignPerformanceResponse(
        Long campaignId,
        boolean active,
        long billableClicks,
        long nonBillableClicks,
        long conversions,
        BigDecimal pendingCommissions,
        BigDecimal validatedCommissions,
        BigDecimal rejectedCommissions) {
}
