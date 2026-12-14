package ma.youcode.affiliatelink.affiliate.dto.response;

import java.math.BigDecimal;

public record BudgetResponse(
        Long campaignId,
        BigDecimal remainingAmount) {
}
