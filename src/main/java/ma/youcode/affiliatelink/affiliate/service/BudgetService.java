package ma.youcode.affiliatelink.affiliate.service;

import java.math.BigDecimal;

public interface BudgetService {

    BigDecimal getRemainingBudget(Long campaignId, Long advertiserId);

    boolean tryReserve(Long campaignId, BigDecimal amount);

    void release(Long campaignId, BigDecimal amount);

}
