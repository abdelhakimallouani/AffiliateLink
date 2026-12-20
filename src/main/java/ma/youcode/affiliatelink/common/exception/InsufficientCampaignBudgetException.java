package ma.youcode.affiliatelink.common.exception;

public class InsufficientCampaignBudgetException extends RuntimeException {

    public InsufficientCampaignBudgetException(Long campaignId) {
        super("Insufficient budget for campaign: " + campaignId);
    }
}
