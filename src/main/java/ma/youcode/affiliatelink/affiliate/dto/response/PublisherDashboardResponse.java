package ma.youcode.affiliatelink.affiliate.dto.response;

import org.springframework.data.domain.Page;

import java.math.BigDecimal;

public record PublisherDashboardResponse(
        long totalBillableClicks,
        long totalNonBillableClicks,
        long totalConversions,
        BigDecimal pendingCommissions,
        BigDecimal validatedCommissions,
        BigDecimal rejectedCommissions,
        Page<PublisherPerformanceResponse> participations) {
}
