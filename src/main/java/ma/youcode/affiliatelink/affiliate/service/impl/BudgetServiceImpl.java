package ma.youcode.affiliatelink.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.entity.CampaignBudget;
import ma.youcode.affiliatelink.affiliate.event.BudgetEpuise;
import ma.youcode.affiliatelink.affiliate.event.BudgetMisAJour;
import ma.youcode.affiliatelink.affiliate.exception.CampaignBudgetNotFoundException;
import ma.youcode.affiliatelink.affiliate.repository.CampaignBudgetRepository;
import ma.youcode.affiliatelink.affiliate.service.BudgetService;
import ma.youcode.affiliatelink.offer.api.OfferApi;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final CampaignBudgetRepository budgetRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final OfferApi offerApi;

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getRemainingBudget(Long campaignId, Long advertiserId) {

        var campaign = offerApi.getCampaignPostbackInfo(campaignId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Campaign not found"));

        if (!campaign.advertiserId().equals(advertiserId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not own this campaign");
        }

        System.out.println("test methode 1 ---------------------------------------------------------------");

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

        BigDecimal totalBudget = offerApi.getCampaignBudget(campaignId)
                .orElseThrow(() -> new CampaignBudgetNotFoundException("Campaign budget not found: " + campaignId));

        budgetRepository.createIfAbsent(campaignId, totalBudget);

        System.out.println("test methode 2---------------------------------------------------------------");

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

    @Override
    @Transactional
    public void release(Long campaignId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Release amount must be greater than zero");
        }

        CampaignBudget budget = budgetRepository
                .findByCampaignIdForUpdate(campaignId)
                .orElseThrow(() -> new CampaignBudgetNotFoundException("Budget not found for campaign: " + campaignId));

        BigDecimal committed = budget.getCommittedAmount();

        if (committed.compareTo(amount) < 0) {
            throw new IllegalStateException("Cannot release more than the committed budget");
        }

        BigDecimal newCommitted = committed.subtract(amount);

        budget.setCommittedAmount(newCommitted);

        BigDecimal remaining = budget.getTotalAmount().subtract(newCommitted);

        eventPublisher.publishEvent(new BudgetMisAJour(campaignId, remaining));
    }
}
