package ma.youcode.affiliatelink.affiliate.exception;

public class CampaignNotAvailableException extends RuntimeException {

    public CampaignNotAvailableException() {
        super("La campagne n'existe pas ou n'est pas active.");
    }
}
