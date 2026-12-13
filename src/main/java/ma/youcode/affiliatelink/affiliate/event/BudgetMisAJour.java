package ma.youcode.affiliatelink.affiliate.event;

import java.math.BigDecimal;

public record BudgetMisAJour(
        Long campaignId,
        BigDecimal remainingAmount) {
}
