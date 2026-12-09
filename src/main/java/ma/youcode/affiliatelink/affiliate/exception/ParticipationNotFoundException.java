package ma.youcode.affiliatelink.affiliate.exception;

public class ParticipationNotFoundException extends RuntimeException {

    public ParticipationNotFoundException() {
        super("Participation introuvable.");
    }
}