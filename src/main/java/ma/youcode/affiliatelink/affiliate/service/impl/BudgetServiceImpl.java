package ma.youcode.affiliatelink.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.entity.CampaignBudget;
import ma.youcode.affiliatelink.affiliate.event.BudgetEpuise;
import ma.youcode.affiliatelink.affiliate.event.BudgetMisAJour;
import ma.youcode.affiliatelink.affiliate.exception.CampaignBudgetNotFoundException;
import ma.youcode.affiliatelink.affiliate.repository.CampaignBudgetRepository;
import ma.youcode.affiliatelink.affiliate.service.BudgetService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final CampaignBudgetRepository budgetRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getRemainingBudget(Long campaignId) {

        CampaignBudget budget = budgetRepository.findByCampaignId(campaignId)
                .orElseThrow(() -> new CampaignBudgetNotFoundException("Budget not found for campaign: " + campaignId));

        return budget.getTotalAmount().subtract(budget.getCommittedAmount());
    }

    @Override
    @Transactional
    public boolean tryReserve(Long campaignId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Commission amount must be greater than zero");
        }

        CampaignBudget budget = budgetRepository.findByCampaignIdForUpdate(campaignId)
                .orElseThrow(() -> new CampaignBudgetNotFoundException("Budget not found for campaign: " + campaignId));

        BigDecimal remaining = budget.getTotalAmount().subtract(budget.getCommittedAmount());

        if (remaining.compareTo(amount) < 0) {
            eventPublisher.publishEvent(new BudgetEpuise(campaignId));
            return false;
        }

        BigDecimal newCommittedAmount = budget.getCommittedAmount().add(amount);

        budget.setCommittedAmount(newCommittedAmount);

        BigDecimal newRemaining = budget.getTotalAmount().subtract(newCommittedAmount);

        eventPublisher.publishEvent(new BudgetMisAJour(campaignId, newRemaining));

        if (newRemaining.compareTo(BigDecimal.ZERO) == 0) {
            eventPublisher.publishEvent(new BudgetEpuise(campaignId));
        }

        return true;
    }
}
