package ma.youcode.affiliatelink.affiliate.service;

import java.math.BigDecimal;

public interface BudgetService {

    BigDecimal getRemainingBudget(Long campaignId);

    boolean tryReserve(Long campaignId, BigDecimal amount);
}
