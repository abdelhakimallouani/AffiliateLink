package ma.youcode.affiliatelink.affiliate.dto.response;

import java.time.LocalDate;

public record DailyClickStatResponse(
        LocalDate date,
        long totalClicks,
        long billableClicks,
        long nonBillableClicks
) {
}