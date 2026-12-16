package ma.youcode.affiliatelink.affiliate.dto.response;

import org.springframework.data.domain.Page;

public record PublisherDailyCommissionsResponse(
        Long campaignId,
        String campaignName,
        Page<DailyCommissionStatResponse> dailyCommissions
) {
}
