package ma.youcode.affiliatelink.affiliate.dto.response;

import org.springframework.data.domain.Page;

public record PublisherDailyClicksResponse(
        Long campaignId,
        String campaignName,
        Page<DailyClickStatResponse> dailyClicks
) {
}